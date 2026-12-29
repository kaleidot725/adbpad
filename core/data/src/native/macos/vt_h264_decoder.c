#include <CoreFoundation/CoreFoundation.h>
#include <CoreMedia/CoreMedia.h>
#include <CoreVideo/CoreVideo.h>
#include <VideoToolbox/VideoToolbox.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>

typedef struct {
    CMVideoFormatDescriptionRef format_desc;
    VTDecompressionSessionRef session;
    uint8_t *sps;
    size_t sps_len;
    uint8_t *pps;
    size_t pps_len;

    // Synchronous decode output target
    uint8_t *out_buf;
    int out_cap;
    int out_w;
    int out_h;
    int decode_status; // 0 = no frame, 1 = ok, -2 = buffer too small
} VtH264Context;

static void vt_release_session(VtH264Context *ctx) {
    if (ctx->session) {
        VTDecompressionSessionWaitForAsynchronousFrames(ctx->session);
        VTDecompressionSessionInvalidate(ctx->session);
        CFRelease(ctx->session);
        ctx->session = NULL;
    }
    if (ctx->format_desc) {
        CFRelease(ctx->format_desc);
        ctx->format_desc = NULL;
    }
}

static void vt_output_callback(
    void *decompressionOutputRefCon,
    void *sourceFrameRefCon,
    OSStatus status,
    VTDecodeInfoFlags infoFlags,
    CVImageBufferRef imageBuffer,
    CMTime presentationTimeStamp,
    CMTime presentationDuration
) {
    (void)sourceFrameRefCon;
    (void)infoFlags;
    (void)presentationTimeStamp;
    (void)presentationDuration;

    VtH264Context *ctx = (VtH264Context *)decompressionOutputRefCon;
    if (!ctx || status != noErr || !imageBuffer) {
        return;
    }

    CVPixelBufferLockBaseAddress(imageBuffer, kCVPixelBufferLock_ReadOnly);
    int width = (int)CVPixelBufferGetWidth(imageBuffer);
    int height = (int)CVPixelBufferGetHeight(imageBuffer);
    size_t bytes_per_row = CVPixelBufferGetBytesPerRow(imageBuffer);
    const uint8_t *base = (const uint8_t *)CVPixelBufferGetBaseAddress(imageBuffer);

    ctx->out_w = width;
    ctx->out_h = height;

    int required = width * height * 4;
    if (!base || required <= 0) {
        ctx->decode_status = -1;
    } else if (required > ctx->out_cap) {
        ctx->decode_status = -2;
    } else {
        size_t dst_stride = (size_t)width * 4;
        if (bytes_per_row == dst_stride) {
            memcpy(ctx->out_buf, base, (size_t)required);
        } else {
            for (int y = 0; y < height; y++) {
                memcpy(ctx->out_buf + (size_t)y * dst_stride, base + (size_t)y * bytes_per_row, dst_stride);
            }
        }
        ctx->decode_status = 1;
    }

    CVPixelBufferUnlockBaseAddress(imageBuffer, kCVPixelBufferLock_ReadOnly);
}

static int vt_recreate_session(VtH264Context *ctx) {
    if (!ctx->sps || !ctx->pps || ctx->sps_len == 0 || ctx->pps_len == 0) {
        return -1;
    }
    vt_release_session(ctx);

    const uint8_t *param_sets[2] = { ctx->sps, ctx->pps };
    size_t param_sizes[2] = { ctx->sps_len, ctx->pps_len };

    OSStatus status = CMVideoFormatDescriptionCreateFromH264ParameterSets(
        kCFAllocatorDefault,
        2,
        param_sets,
        param_sizes,
        4,
        &ctx->format_desc
    );
    if (status != noErr || !ctx->format_desc) {
        return -1;
    }

    CFMutableDictionaryRef attrs = CFDictionaryCreateMutable(
        kCFAllocatorDefault,
        1,
        &kCFTypeDictionaryKeyCallBacks,
        &kCFTypeDictionaryValueCallBacks
    );
    int32_t pix_fmt = kCVPixelFormatType_32BGRA;
    CFNumberRef pix_fmt_num = CFNumberCreate(kCFAllocatorDefault, kCFNumberSInt32Type, &pix_fmt);
    CFDictionarySetValue(attrs, kCVPixelBufferPixelFormatTypeKey, pix_fmt_num);
    CFRelease(pix_fmt_num);

    VTDecompressionOutputCallbackRecord cb;
    cb.decompressionOutputCallback = vt_output_callback;
    cb.decompressionOutputRefCon = ctx;

    status = VTDecompressionSessionCreate(
        kCFAllocatorDefault,
        ctx->format_desc,
        NULL,
        attrs,
        &cb,
        &ctx->session
    );
    CFRelease(attrs);

    if (status != noErr || !ctx->session) {
        vt_release_session(ctx);
        return -1;
    }

    VTSessionSetProperty(ctx->session, kVTDecompressionPropertyKey_RealTime, kCFBooleanTrue);
    return 0;
}

static int find_start_code(const uint8_t *data, int len, int offset, int *sc_len) {
    for (int i = offset; i <= len - 3; i++) {
        if (data[i] == 0 && data[i + 1] == 0) {
            if (data[i + 2] == 1) {
                *sc_len = 3;
                return i;
            }
            if (i <= len - 4 && data[i + 2] == 0 && data[i + 3] == 1) {
                *sc_len = 4;
                return i;
            }
        }
    }
    return -1;
}

void *vt_decoder_create(void) {
    VtH264Context *ctx = (VtH264Context *)calloc(1, sizeof(VtH264Context));
    return ctx;
}

void vt_decoder_destroy(void *handle) {
    VtH264Context *ctx = (VtH264Context *)handle;
    if (!ctx) return;
    vt_release_session(ctx);
    free(ctx->sps);
    free(ctx->pps);
    free(ctx);
}

static void store_param_set(uint8_t **dst, size_t *dst_len, const uint8_t *src, size_t src_len) {
    free(*dst);
    *dst = (uint8_t *)malloc(src_len);
    if (*dst) {
        memcpy(*dst, src, src_len);
        *dst_len = src_len;
    } else {
        *dst_len = 0;
    }
}

int vt_decoder_decode_annexb(
    void *handle,
    const uint8_t *data,
    int len,
    uint8_t *out_bgra,
    int out_cap,
    int *out_w,
    int *out_h
) {
    VtH264Context *ctx = (VtH264Context *)handle;
    if (!ctx || !data || len <= 0) return -1;

    // Worst-case AVCC size is len + 64
    uint8_t *avcc = (uint8_t *)malloc((size_t)len + 64);
    if (!avcc) return -1;
    int avcc_pos = 0;
    int params_updated = 0;

    int sc_len = 0;
    int pos = find_start_code(data, len, 0, &sc_len);
    while (pos >= 0) {
        int nal_start = pos + sc_len;
        int next_sc_len = 0;
        int next_pos = find_start_code(data, len, nal_start, &next_sc_len);
        int nal_end = (next_pos >= 0) ? next_pos : len;
        int nal_len = nal_end - nal_start;

        if (nal_len > 0) {
            uint8_t nal_type = data[nal_start] & 0x1F;
            if (nal_type == 7) {
                store_param_set(&ctx->sps, &ctx->sps_len, data + nal_start, (size_t)nal_len);
                params_updated = 1;
            } else if (nal_type == 8) {
                store_param_set(&ctx->pps, &ctx->pps_len, data + nal_start, (size_t)nal_len);
                params_updated = 1;
            } else if (nal_type != 6 && nal_type != 9) {
                // Append length-prefixed AVCC NAL unit (skip SEI/AUD)
                uint32_t n = (uint32_t)nal_len;
                avcc[avcc_pos++] = (uint8_t)((n >> 24) & 0xFF);
                avcc[avcc_pos++] = (uint8_t)((n >> 16) & 0xFF);
                avcc[avcc_pos++] = (uint8_t)((n >> 8) & 0xFF);
                avcc[avcc_pos++] = (uint8_t)(n & 0xFF);
                memcpy(avcc + avcc_pos, data + nal_start, (size_t)nal_len);
                avcc_pos += nal_len;
            }
        }
        pos = next_pos;
        sc_len = next_sc_len;
    }

    if (params_updated && ctx->sps && ctx->pps) {
        if (vt_recreate_session(ctx) != 0) {
            free(avcc);
            return -1;
        }
    }

    if (avcc_pos == 0 || !ctx->session || !ctx->format_desc) {
        free(avcc);
        return 0;
    }

    CMBlockBufferRef block_buf = NULL;
    OSStatus status = CMBlockBufferCreateWithMemoryBlock(
        kCFAllocatorDefault,
        avcc,
        (size_t)avcc_pos,
        kCFAllocatorDefault,
        NULL,
        0,
        (size_t)avcc_pos,
        0,
        &block_buf
    );
    if (status != noErr || !block_buf) {
        free(avcc);
        return -1;
    }

    CMSampleBufferRef sample_buf = NULL;
    const size_t sample_size = (size_t)avcc_pos;
    status = CMSampleBufferCreateReady(
        kCFAllocatorDefault,
        block_buf,
        ctx->format_desc,
        1,
        0,
        NULL,
        1,
        &sample_size,
        &sample_buf
    );
    CFRelease(block_buf);
    if (status != noErr || !sample_buf) {
        return -1;
    }

    ctx->out_buf = out_bgra;
    ctx->out_cap = out_cap;
    ctx->decode_status = 0;

    VTDecodeInfoFlags flags_out = 0;
    status = VTDecompressionSessionDecodeFrame(
        ctx->session,
        sample_buf,
        0, // synchronous decode
        NULL,
        &flags_out
    );
    CFRelease(sample_buf);

    if (status != noErr) {
        return -1;
    }
    if (out_w) *out_w = ctx->out_w;
    if (out_h) *out_h = ctx->out_h;
    return ctx->decode_status;
}
