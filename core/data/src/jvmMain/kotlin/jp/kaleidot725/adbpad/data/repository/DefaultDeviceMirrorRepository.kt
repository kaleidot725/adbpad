package jp.kaleidot725.adbpad.data.repository

import com.github.michaelbull.result.Err
import com.github.michaelbull.result.Ok
import com.github.michaelbull.result.Result
import dadb.AdbStream
import dadb.Dadb
import jp.kaleidot725.adbpad.data.local.AdbClient
import jp.kaleidot725.adbpad.data.local.mirror.H264FrameDecoder
import jp.kaleidot725.adbpad.data.local.mirror.ScrcpyControlProtocol
import jp.kaleidot725.adbpad.data.local.mirror.VideoToolboxH264Decoder
import jp.kaleidot725.adbpad.domain.model.device.Device
import jp.kaleidot725.adbpad.domain.model.error.AdbPadError
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorFrame
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorSessionState
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStream
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorStreamTarget
import jp.kaleidot725.adbpad.domain.model.mirror.MirrorTouchAction
import jp.kaleidot725.adbpad.domain.model.scrcpy.ScrcpyNewDisplayProfile
import jp.kaleidot725.adbpad.domain.repository.DeviceMirrorRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.BufferedSink
import okio.BufferedSource
import java.io.File
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.random.Random

class DefaultDeviceMirrorRepository(
    private val adbClient: AdbClient,
) : DeviceMirrorRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val stateLock = Any()
    private val streamMutexes = ConcurrentHashMap<String, Mutex>()
    private val activeSessions = ConcurrentHashMap<String, ActiveMirrorSession>()
    private val frameCounter = AtomicLong(0L)

    override val isEmbeddedSupported: StateFlow<Boolean> = MutableStateFlow(VideoToolboxH264Decoder.isSupported()).asStateFlow()

    private val _streams = MutableStateFlow<List<MirrorStream>>(emptyList())
    override val streams: StateFlow<List<MirrorStream>> = _streams.asStateFlow()

    private val _activeStreamId = MutableStateFlow<String?>(null)
    override val activeStreamId: StateFlow<String?> = _activeStreamId.asStateFlow()

    private val _latestFrames = MutableStateFlow<Map<String, MirrorFrame>>(emptyMap())
    override val latestFrames: StateFlow<Map<String, MirrorFrame>> = _latestFrames.asStateFlow()

    private val _openPaneRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    override val openPaneRequests: Flow<Unit> = _openPaneRequests.asSharedFlow()

    private val _sessionState = MutableStateFlow<MirrorSessionState>(MirrorSessionState.Idle)
    override val sessionState: StateFlow<MirrorSessionState> = _sessionState.asStateFlow()

    private val _latestFrame = MutableStateFlow<MirrorFrame?>(null)
    override val latestFrame: StateFlow<MirrorFrame?> = _latestFrame.asStateFlow()

    override suspend fun start(
        device: Device,
        activate: Boolean,
    ): Result<Unit, AdbPadError> {
        closeStreamsForOtherDevices(device.serial)
        return startStreamInternal(
            streamId = MAIN_STREAM_ID,
            device = device,
            deviceName = device.displayName,
            target = MirrorStreamTarget.DeviceDisplay,
            activate = activate,
        )
    }

    override suspend fun startVirtualDisplay(
        device: Device,
        profile: ScrcpyNewDisplayProfile,
    ): Result<Unit, AdbPadError> {
        closeStreamsForOtherDevices(device.serial)
        _openPaneRequests.tryEmit(Unit)
        val streamId = virtualDisplayStreamId(device.serial, profile.id)
        val displayName = profile.displayName.ifBlank { profile.shortSpec }
        return startStreamInternal(
            streamId = streamId,
            device = device,
            deviceName = displayName,
            target = MirrorStreamTarget.VirtualDisplay(profile),
            activate = true,
        )
    }

    override fun selectStream(streamId: String) {
        synchronized(stateLock) {
            if (_streams.value.any { it.id == streamId }) {
                _activeStreamId.value = streamId
                syncActiveSnapshotsLocked()
            }
        }
    }

    override suspend fun reconnectStream(streamId: String): Result<Unit, AdbPadError> {
        val stream =
            _streams.value.firstOrNull { it.id == streamId }
                ?: return Err(AdbPadError.NotFound("Mirror stream not found: $streamId"))
        return startStreamInternal(
            streamId = stream.id,
            device = stream.device,
            deviceName = stream.deviceName,
            target = stream.target,
            activate = true,
        )
    }

    override suspend fun closeStream(streamId: String) {
        val mutex = streamMutex(streamId)
        mutex.withLock {
            stopSessionInternal(streamId)
            synchronized(stateLock) {
                val remaining = _streams.value.filterNot { it.id == streamId }
                _streams.value = remaining
                _latestFrames.value = _latestFrames.value - streamId
                if (_activeStreamId.value == streamId) {
                    _activeStreamId.value = remaining.firstOrNull()?.id
                }
                syncActiveSnapshotsLocked()
            }
        }
    }

    override suspend fun stop() {
        val ids =
            synchronized(stateLock) {
                (_streams.value.map { it.id } + activeSessions.keys).distinct()
            }
        ids.forEach { id ->
            streamMutex(id).withLock {
                stopSessionInternal(id)
            }
        }
        synchronized(stateLock) {
            _streams.value = emptyList()
            _activeStreamId.value = null
            _latestFrames.value = emptyMap()
            _sessionState.value = MirrorSessionState.Idle
            _latestFrame.value = null
        }
    }

    override suspend fun sendTouch(
        streamId: String,
        action: MirrorTouchAction,
        x: Int,
        y: Int,
        screenWidth: Int,
        screenHeight: Int,
    ) {
        val packet = ScrcpyControlProtocol.encodeTouchEvent(action, x, y, screenWidth, screenHeight)
        writeControlPacket(streamId, packet)
    }

    override suspend fun sendScroll(
        streamId: String,
        x: Int,
        y: Int,
        screenWidth: Int,
        screenHeight: Int,
        horizontalScroll: Float,
        verticalScroll: Float,
    ) {
        val packet = ScrcpyControlProtocol.encodeScrollEvent(x, y, screenWidth, screenHeight, horizontalScroll, verticalScroll)
        writeControlPacket(streamId, packet)
    }

    override suspend fun sendKeyCode(
        streamId: String,
        keyCode: Int,
        isDown: Boolean,
        metaState: Int,
    ) {
        val packet = ScrcpyControlProtocol.encodeKeyCode(keyCode, isDown, metaState = metaState)
        writeControlPacket(streamId, packet)
    }

    override suspend fun sendText(
        streamId: String,
        text: String,
    ) {
        if (text.isEmpty()) return
        val packet = ScrcpyControlProtocol.encodeText(text)
        writeControlPacket(streamId, packet)
    }

    private suspend fun closeStreamsForOtherDevices(deviceSerial: String) {
        val staleIds =
            _streams.value
                .filter { it.device.serial != deviceSerial }
                .map { it.id }
        staleIds.forEach { closeStream(it) }
    }

    private suspend fun startStreamInternal(
        streamId: String,
        device: Device,
        deviceName: String,
        target: MirrorStreamTarget,
        activate: Boolean,
    ): Result<Unit, AdbPadError> =
        streamMutex(streamId).withLock {
            stopSessionInternal(streamId)
            if (!isEmbeddedSupported.value) {
                val error = AdbPadError.Unknown("Embedded standalone mirror currently requires macOS VideoToolbox")
                upsertStream(
                    stream =
                        MirrorStream(
                            id = streamId,
                            deviceName = deviceName,
                            device = device,
                            target = target,
                            sessionState = MirrorSessionState.Error(error),
                        ),
                    activate = activate,
                )
                return@withLock Err(error)
            }

            upsertStream(
                stream =
                    MirrorStream(
                        id = streamId,
                        deviceName = deviceName,
                        device = device,
                        target = target,
                        sessionState = MirrorSessionState.Connecting(device.serial),
                    ),
                activate = activate,
            )
            clearFrame(streamId)

            withContext(Dispatchers.IO) {
                try {
                    val scid = Random.nextInt(1, 0x7FFFFFFF)
                    val scidHex = String.format("%08x", scid)
                    val remoteServerPath = "$REMOTE_SERVER_PREFIX-$scidHex.jar"
                    val serverJar = extractServerJar()
                    adbClient.push(
                        serial = device.serial,
                        source = serverJar,
                        remotePath = remoteServerPath,
                    )
                    val serverCommand =
                        buildServerCommand(
                            scidHex = scidHex,
                            target = target,
                            remoteServerPath = remoteServerPath,
                        )

                    val (serverDadb, serverStream) = adbClient.openStream(device.serial, serverCommand)
                    val socketDestination = "localabstract:scrcpy_$scidHex"

                    val (videoDadb, videoStream) = openSocketWithRetry(device.serial, socketDestination)
                    val videoSource = videoStream.source
                    // Wait for the server's dummy byte confirming socket readiness
                    videoSource.readByte()

                    val (controlDadb, controlStream) = openSocketWithRetry(device.serial, socketDestination)
                    val controlSink = controlStream.sink

                    val deviceNameBytes = videoSource.readByteArray(64L)
                    val parsedName =
                        deviceNameBytes
                            .takeWhile { it != 0.toByte() }
                            .toByteArray()
                            .toString(StandardCharsets.UTF_8)
                            .ifBlank { device.displayName }

                    // scrcpy 5.1 codec header: 4-byte codecId (initial resolution arrives in the first size packet)
                    videoSource.readInt()

                    val decoder = VideoToolboxH264Decoder()
                    val resolvedName =
                        when (target) {
                            MirrorStreamTarget.DeviceDisplay -> parsedName
                            is MirrorStreamTarget.VirtualDisplay -> deviceName
                        }

                    updateStreamState(
                        streamId = streamId,
                        deviceName = resolvedName,
                        sessionState =
                            MirrorSessionState.Streaming(
                                deviceSerial = device.serial,
                                deviceName = resolvedName,
                                width = 0,
                                height = 0,
                            ),
                    )

                    val readerJob =
                        scope.launch {
                            readVideoLoop(
                                streamId = streamId,
                                deviceSerial = device.serial,
                                displayName = resolvedName,
                                source = videoSource,
                                decoder = decoder,
                            )
                        }

                    activeSessions[streamId] =
                        ActiveMirrorSession(
                            serverDadb = serverDadb,
                            serverStream = serverStream,
                            videoDadb = videoDadb,
                            videoStream = videoStream,
                            controlDadb = controlDadb,
                            controlStream = controlStream,
                            controlSink = controlSink,
                            controlWriteMutex = Mutex(),
                            decoder = decoder,
                            readerJob = readerJob,
                        )

                    Ok(Unit)
                } catch (e: CancellationException) {
                    stopSessionInternal(streamId)
                    throw e
                } catch (e: Exception) {
                    val error = AdbPadError.Adb(e.message ?: "Failed to start embedded mirror session")
                    updateStreamState(
                        streamId = streamId,
                        sessionState = MirrorSessionState.Error(error),
                    )
                    stopSessionInternal(streamId)
                    Err(error)
                }
            }
        }

    private suspend fun writeControlPacket(
        streamId: String,
        packet: ByteArray,
    ) {
        val session = activeSessions[streamId] ?: return
        session.controlWriteMutex.withLock {
            withContext(Dispatchers.IO) {
                runCatching {
                    session.controlSink.write(packet)
                    session.controlSink.flush()
                }
            }
        }
    }

    private suspend fun readVideoLoop(
        streamId: String,
        deviceSerial: String,
        displayName: String,
        source: BufferedSource,
        decoder: H264FrameDecoder,
    ) {
        try {
            while (scope.isActive) {
                // scrcpy 5.1 12-byte packet header:
                // - Bit 31 of word0 set (0x80000000): video size packet -> word1=width, word2=height (0 payload bytes)
                // - Otherwise: (word0, word1)=ptsAndFlags, word2=packetSize followed by Annex-B H.264 payload
                val word0 = source.readInt()
                val word1 = source.readInt()
                val word2 = source.readInt()
                if ((word0 and PACKET_FLAG_SIZE_MASK) != 0) {
                    val width = word1
                    val height = word2
                    if (width > 0 && height > 0) {
                        updateStreamingSize(streamId, width, height)
                    }
                    continue
                }

                val packetSize = word2
                if (packetSize <= 0 || packetSize > MAX_PACKET_BYTES) {
                    throw IOException("Invalid scrcpy video packet size: $packetSize")
                }
                val packetBytes = source.readByteArray(packetSize.toLong())
                val decoded = decoder.decodeAnnexB(packetBytes) ?: continue
                val frame =
                    MirrorFrame(
                        width = decoded.width,
                        height = decoded.height,
                        bgraBytes = decoded.bgraBytes,
                        frameNumber = frameCounter.incrementAndGet(),
                    )
                updateFrame(streamId, frame)
                updateStreamingSize(streamId, decoded.width, decoded.height)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val currentStream = _streams.value.firstOrNull { it.id == streamId }
            if (currentStream?.sessionState is MirrorSessionState.Streaming) {
                updateStreamState(
                    streamId = streamId,
                    sessionState =
                        MirrorSessionState.Error(
                            AdbPadError.Adb(e.message ?: "Mirror video stream disconnected ($deviceSerial / $displayName)"),
                        ),
                )
            }
        }
    }

    private suspend fun openSocketWithRetry(
        serial: String,
        destination: String,
    ): Pair<Dadb, AdbStream> {
        var lastError: Exception? = null
        repeat(SOCKET_CONNECT_RETRIES) {
            try {
                return adbClient.openStream(serial, destination)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
                delay(SOCKET_RETRY_DELAY_MS)
            }
        }
        throw lastError ?: IOException("Failed to connect to $destination")
    }

    private fun stopSessionInternal(streamId: String) {
        val session = activeSessions.remove(streamId) ?: return
        session.readerJob.cancel()
        runCatching { session.controlStream.close() }
        runCatching { session.controlDadb.close() }
        runCatching { session.videoStream.close() }
        runCatching { session.videoDadb.close() }
        runCatching { session.serverStream.close() }
        runCatching { session.serverDadb.close() }
        runCatching { session.decoder.close() }
    }

    private fun streamMutex(streamId: String): Mutex = streamMutexes.computeIfAbsent(streamId) { Mutex() }

    private fun upsertStream(
        stream: MirrorStream,
        activate: Boolean,
    ) {
        synchronized(stateLock) {
            val current = _streams.value
            val existingIndex = current.indexOfFirst { it.id == stream.id }
            val updated =
                if (existingIndex >= 0) {
                    current.toMutableList().apply { this[existingIndex] = stream }
                } else if (stream.target is MirrorStreamTarget.DeviceDisplay) {
                    listOf(stream) + current
                } else {
                    current + stream
                }
            _streams.value = updated
            if (activate || _activeStreamId.value == null) {
                _activeStreamId.value = stream.id
            }
            syncActiveSnapshotsLocked()
        }
    }

    private fun updateStreamState(
        streamId: String,
        sessionState: MirrorSessionState,
        deviceName: String? = null,
    ) {
        synchronized(stateLock) {
            val current = _streams.value
            val idx = current.indexOfFirst { it.id == streamId }
            if (idx < 0) return
            val existing = current[idx]
            val updated =
                current.toMutableList().apply {
                    this[idx] = existing.copy(deviceName = deviceName ?: existing.deviceName, sessionState = sessionState)
                }
            _streams.value = updated
            syncActiveSnapshotsLocked()
        }
    }

    private fun updateStreamingSize(
        streamId: String,
        width: Int,
        height: Int,
    ) {
        synchronized(stateLock) {
            val current = _streams.value
            val idx = current.indexOfFirst { it.id == streamId }
            if (idx < 0) return
            val existing = current[idx]
            val state = existing.sessionState
            if (state is MirrorSessionState.Streaming && (state.width != width || state.height != height)) {
                val updated =
                    current.toMutableList().apply {
                        this[idx] = existing.copy(sessionState = state.copy(width = width, height = height))
                    }
                _streams.value = updated
                syncActiveSnapshotsLocked()
            }
        }
    }

    private fun updateFrame(
        streamId: String,
        frame: MirrorFrame,
    ) {
        synchronized(stateLock) {
            if (_streams.value.none { it.id == streamId }) return
            _latestFrames.value = _latestFrames.value + (streamId to frame)
            syncActiveSnapshotsLocked()
        }
    }

    private fun clearFrame(streamId: String) {
        synchronized(stateLock) {
            _latestFrames.value = _latestFrames.value - streamId
            syncActiveSnapshotsLocked()
        }
    }

    private fun syncActiveSnapshotsLocked() {
        val activeId = _activeStreamId.value
        val activeStream = _streams.value.firstOrNull { it.id == activeId }
        _sessionState.value = activeStream?.sessionState ?: MirrorSessionState.Idle
        _latestFrame.value = activeId?.let { _latestFrames.value[it] }
    }

    private fun extractServerJar(): File {
        cachedServerJar?.takeIf { it.exists() && it.length() > 0 }?.let { return it }
        val stream =
            Thread
                .currentThread()
                .contextClassLoader
                .getResourceAsStream(SERVER_RESOURCE_PATH)
                ?: throw IOException("Bundled scrcpy-server resource not found: $SERVER_RESOURCE_PATH")
        val tempFile = File.createTempFile("adbpad-scrcpy-server-", ".jar")
        tempFile.deleteOnExit()
        stream.use { input ->
            tempFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        cachedServerJar = tempFile
        return tempFile
    }

    private class ActiveMirrorSession(
        val serverDadb: Dadb,
        val serverStream: AdbStream,
        val videoDadb: Dadb,
        val videoStream: AdbStream,
        val controlDadb: Dadb,
        val controlStream: AdbStream,
        val controlSink: BufferedSink,
        val controlWriteMutex: Mutex,
        val decoder: H264FrameDecoder,
        val readerJob: Job,
    )

    companion object {
        internal const val MAIN_STREAM_ID = "device-main"

        internal fun virtualDisplayStreamId(
            deviceSerial: String,
            profileId: String,
        ): String = "virtual-$deviceSerial-$profileId"

        private const val SCRCPY_SERVER_VERSION = "5.1"
        private const val SERVER_RESOURCE_PATH = "scrcpy/scrcpy-server"
        private const val REMOTE_SERVER_PREFIX = "/data/local/tmp/adbpad-scrcpy-server"
        private const val REMOTE_SERVER_PATH = "$REMOTE_SERVER_PREFIX.jar"
        private const val SOCKET_CONNECT_RETRIES = 40
        private const val SOCKET_RETRY_DELAY_MS = 100L
        private const val MAX_PACKET_BYTES = 16 * 1024 * 1024
        private const val PACKET_FLAG_SIZE_MASK = Int.MIN_VALUE
        private const val DEFAULT_MAX_SIZE = 1080
        private const val DEFAULT_MAX_FPS = 60
        private const val DEFAULT_BIT_RATE = 4_000_000

        @Volatile
        private var cachedServerJar: File? = null

        internal fun buildServerCommand(
            scidHex: String,
            target: MirrorStreamTarget,
            remoteServerPath: String = REMOTE_SERVER_PATH,
        ): String {
            val args =
                mutableListOf(
                    "CLASSPATH=$remoteServerPath",
                    "app_process",
                    "/",
                    "com.genymobile.scrcpy.Server",
                    SCRCPY_SERVER_VERSION,
                    "scid=$scidHex",
                    "tunnel_forward=true",
                    "audio=false",
                    "control=true",
                    "video_codec=h264",
                    "send_device_meta=true",
                    "send_frame_meta=true",
                    "send_dummy_byte=true",
                )

            when (target) {
                MirrorStreamTarget.DeviceDisplay -> {
                    args += "max_size=$DEFAULT_MAX_SIZE"
                    args += "max_fps=$DEFAULT_MAX_FPS"
                    args += "video_bit_rate=$DEFAULT_BIT_RATE"
                }

                is MirrorStreamTarget.VirtualDisplay -> {
                    val profile = target.profile
                    val options = profile.options
                    val dpi = profile.densityDpi
                    val newDisplaySpec =
                        if (dpi != null && dpi > 0) {
                            "${profile.width}x${profile.height}/$dpi"
                        } else {
                            "${profile.width}x${profile.height}"
                        }
                    args += "new_display=$newDisplaySpec"
                    options.maxSize?.takeIf { it > 0 }?.let { args += "max_size=$it" }
                    val fps =
                        options.maxFps?.takeIf { it > 0 }
                            ?: profile.refreshRateHz?.takeIf { it > 0 }
                            ?: DEFAULT_MAX_FPS
                    args += "max_fps=$fps"
                    val bitRate = options.videoBitRate?.takeIf { it > 0 } ?: DEFAULT_BIT_RATE
                    args += "video_bit_rate=$bitRate"
                    if (options.showTouches) args += "show_touches=true"
                    if (options.stayAwake) args += "stay_awake=true"
                }
            }

            return "shell:${args.joinToString(" ")}"
        }
    }
}
