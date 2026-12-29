package jp.kaleidot725.adbpad.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import jp.kaleidot725.adbpad.domain.model.setting.Appearance

enum class AdbPadThemeVariant {
    LIGHT,
    DARK,
    FOREST,
    SAND,
    NIGHT_SEA,
    SAKURA,
    MATCHA,
    SKY,
    PAPER,
    LAVENDER,
    MIDNIGHT,
    ESPRESSO,
    SUNSET,
    DRACULA,
    NORD,
    ;

    val isDark: Boolean
        get() =
            this == DARK ||
                this == FOREST ||
                this == NIGHT_SEA ||
                this == MIDNIGHT ||
                this == ESPRESSO ||
                this == SUNSET ||
                this == DRACULA ||
                this == NORD
}

@Immutable
data class AdbPadPalette(
    val canvasDefault: Color,
    val canvasSubtle: Color,
    val canvasInset: Color,
    val borderDefault: Color,
    val borderMuted: Color,
    val fgDefault: Color,
    val fgMuted: Color,
    val fgSubtle: Color,
    val accentFg: Color,
    val accentEmphasis: Color,
    val accentSubtle: Color,
    val successFg: Color,
    val attentionFg: Color,
    val dangerFg: Color,
    val doneFg: Color,
)

fun resolveThemeVariant(
    appearance: Appearance,
    systemDark: Boolean,
): AdbPadThemeVariant =
    when (appearance) {
        Appearance.SYSTEM -> if (systemDark) AdbPadThemeVariant.DARK else AdbPadThemeVariant.LIGHT
        Appearance.LIGHT -> AdbPadThemeVariant.LIGHT
        Appearance.DARK -> AdbPadThemeVariant.DARK
        Appearance.FOREST -> AdbPadThemeVariant.FOREST
        Appearance.SAND -> AdbPadThemeVariant.SAND
        Appearance.NIGHT_SEA -> AdbPadThemeVariant.NIGHT_SEA
        Appearance.SAKURA -> AdbPadThemeVariant.SAKURA
        Appearance.MATCHA -> AdbPadThemeVariant.MATCHA
        Appearance.SKY -> AdbPadThemeVariant.SKY
        Appearance.PAPER -> AdbPadThemeVariant.PAPER
        Appearance.LAVENDER -> AdbPadThemeVariant.LAVENDER
        Appearance.MIDNIGHT -> AdbPadThemeVariant.MIDNIGHT
        Appearance.ESPRESSO -> AdbPadThemeVariant.ESPRESSO
        Appearance.SUNSET -> AdbPadThemeVariant.SUNSET
        Appearance.DRACULA -> AdbPadThemeVariant.DRACULA
        Appearance.NORD -> AdbPadThemeVariant.NORD
    }

val AdbPadLightPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFFFFFFFF),
        canvasSubtle = Color(0xFFF6F8FA),
        canvasInset = Color(0xFFEFF2F5),
        borderDefault = Color(0xFFD0D7DE),
        borderMuted = Color(0xFFD8DEE4),
        fgDefault = Color(0xFF1F2328),
        fgMuted = Color(0xFF656D76),
        fgSubtle = Color(0xFF6E7781),
        accentFg = Color(0xFF059669),
        accentEmphasis = Color(0xFF047857),
        accentSubtle = Color(0xFFD1FAE5),
        successFg = Color(0xFF1A7F37),
        attentionFg = Color(0xFF9A6700),
        dangerFg = Color(0xFFCF222E),
        doneFg = Color(0xFF8250DF),
    )

val AdbPadDarkPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFF0D1117),
        canvasSubtle = Color(0xFF161B22),
        canvasInset = Color(0xFF21262D),
        borderDefault = Color(0xFF30363D),
        borderMuted = Color(0xFF21262D),
        fgDefault = Color(0xFFE6EDF3),
        fgMuted = Color(0xFF8B949E),
        fgSubtle = Color(0xFF6E7681),
        accentFg = Color(0xFF34D399),
        accentEmphasis = Color(0xFF10B981),
        accentSubtle = Color(0xFF102A22),
        successFg = Color(0xFF3FB950),
        attentionFg = Color(0xFFD29922),
        dangerFg = Color(0xFFF85149),
        doneFg = Color(0xFFA371F7),
    )

val AdbPadForestPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFF0F1A15),
        canvasSubtle = Color(0xFF15241D),
        canvasInset = Color(0xFF1D3027),
        borderDefault = Color(0xFF2B4337),
        borderMuted = Color(0xFF21352B),
        fgDefault = Color(0xFFE5EFE8),
        fgMuted = Color(0xFF91A89B),
        fgSubtle = Color(0xFF6B8476),
        accentFg = Color(0xFF56C288),
        accentEmphasis = Color(0xFF2B8A5B),
        accentSubtle = Color(0xFF173527),
        successFg = Color(0xFF5AD193),
        attentionFg = Color(0xFFD9B252),
        dangerFg = Color(0xFFEB6F6B),
        doneFg = Color(0xFF9FB8FF),
    )

val AdbPadSandPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFFFAF6EE),
        canvasSubtle = Color(0xFFF2EBDC),
        canvasInset = Color(0xFFE9DFCC),
        borderDefault = Color(0xFFD7CAB3),
        borderMuted = Color(0xFFE3D8C5),
        fgDefault = Color(0xFF2E261D),
        fgMuted = Color(0xFF6E6151),
        fgSubtle = Color(0xFF8C7E6B),
        accentFg = Color(0xFFB35C2E),
        accentEmphasis = Color(0xFF9F4E24),
        accentSubtle = Color(0xFFF7E4D5),
        successFg = Color(0xFF2F6B4A),
        attentionFg = Color(0xFFA66B14),
        dangerFg = Color(0xFFC23B2B),
        doneFg = Color(0xFF7A568C),
    )

val AdbPadNightSeaPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFF081320),
        canvasSubtle = Color(0xFF0D1C2E),
        canvasInset = Color(0xFF14273E),
        borderDefault = Color(0xFF1F3854),
        borderMuted = Color(0xFF172C44),
        fgDefault = Color(0xFFE4EEF8),
        fgMuted = Color(0xFF8AA4BF),
        fgSubtle = Color(0xFF637E9B),
        accentFg = Color(0xFF38BDF8),
        accentEmphasis = Color(0xFF0284C7),
        accentSubtle = Color(0xFF0F2D46),
        successFg = Color(0xFF2DD4BF),
        attentionFg = Color(0xFFFBBF24),
        dangerFg = Color(0xFFFB7185),
        doneFg = Color(0xFFA78BFA),
    )

val AdbPadSakuraPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFFFDF6F8),
        canvasSubtle = Color(0xFFF7EBF0),
        canvasInset = Color(0xFFF0DEE6),
        borderDefault = Color(0xFFE2C6D2),
        borderMuted = Color(0xFFECD5DF),
        fgDefault = Color(0xFF331E27),
        fgMuted = Color(0xFF735663),
        fgSubtle = Color(0xFF947784),
        accentFg = Color(0xFFC94B72),
        accentEmphasis = Color(0xFFB53B62),
        accentSubtle = Color(0xFFFCE2EB),
        successFg = Color(0xFF2D6B4D),
        attentionFg = Color(0xFFB06D18),
        dangerFg = Color(0xFFC92A3E),
        doneFg = Color(0xFF8B54A8),
    )

val AdbPadMatchaPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFFF6F9F2),
        canvasSubtle = Color(0xFFECF2E5),
        canvasInset = Color(0xFFE1EBD6),
        borderDefault = Color(0xFFC8D6B9),
        borderMuted = Color(0xFFD7E3CA),
        fgDefault = Color(0xFF202B1E),
        fgMuted = Color(0xFF5A6B56),
        fgSubtle = Color(0xFF798C74),
        accentFg = Color(0xFF4A7C44),
        accentEmphasis = Color(0xFF3B6936),
        accentSubtle = Color(0xFFDFEFDB),
        successFg = Color(0xFF256840),
        attentionFg = Color(0xFF9C6D16),
        dangerFg = Color(0xFFC43B35),
        doneFg = Color(0xFF6B5A9E),
    )

val AdbPadSkyPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFFF4F9FD),
        canvasSubtle = Color(0xFFEAF3FA),
        canvasInset = Color(0xFFDDEBF6),
        borderDefault = Color(0xFFC0D6E8),
        borderMuted = Color(0xFFD2E2F0),
        fgDefault = Color(0xFF172636),
        fgMuted = Color(0xFF51687D),
        fgSubtle = Color(0xFF71879C),
        accentFg = Color(0xFF0284C7),
        accentEmphasis = Color(0xFF0369A1),
        accentSubtle = Color(0xFFD9F0FC),
        successFg = Color(0xFF16734A),
        attentionFg = Color(0xFFA86A0E),
        dangerFg = Color(0xFFCF2E3A),
        doneFg = Color(0xFF6D52C7),
    )

val AdbPadPaperPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFFFCFBF7),
        canvasSubtle = Color(0xFFF4F2EB),
        canvasInset = Color(0xFFEAE7DD),
        borderDefault = Color(0xFFD6D2C4),
        borderMuted = Color(0xFFE3DFD3),
        fgDefault = Color(0xFF1E2229),
        fgMuted = Color(0xFF5E636B),
        fgSubtle = Color(0xFF7D828A),
        accentFg = Color(0xFF1D4E89),
        accentEmphasis = Color(0xFF163D6B),
        accentSubtle = Color(0xFFDDE8F5),
        successFg = Color(0xFF20603D),
        attentionFg = Color(0xFF9A6510),
        dangerFg = Color(0xFFB83232),
        doneFg = Color(0xFF644A8E),
    )

val AdbPadLavenderPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFFF8F6FC),
        canvasSubtle = Color(0xFFF0ECF7),
        canvasInset = Color(0xFFE6DFF2),
        borderDefault = Color(0xFFD0C5E3),
        borderMuted = Color(0xFFDFD7EC),
        fgDefault = Color(0xFF241E33),
        fgMuted = Color(0xFF615875),
        fgSubtle = Color(0xFF817796),
        accentFg = Color(0xFF7C4DFF),
        accentEmphasis = Color(0xFF6538E6),
        accentSubtle = Color(0xFFEBE3FF),
        successFg = Color(0xFF216B4B),
        attentionFg = Color(0xFFA86B14),
        dangerFg = Color(0xFFC9324B),
        doneFg = Color(0xFF9C4DCC),
    )

val AdbPadMidnightPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFF090A14),
        canvasSubtle = Color(0xFF111322),
        canvasInset = Color(0xFF1A1D33),
        borderDefault = Color(0xFF2A2E4D),
        borderMuted = Color(0xFF1E223A),
        fgDefault = Color(0xFFECEEF8),
        fgMuted = Color(0xFF9399B8),
        fgSubtle = Color(0xFF6B7191),
        accentFg = Color(0xFFEAB308),
        accentEmphasis = Color(0xFFCA8A04),
        accentSubtle = Color(0xFF2E2712),
        successFg = Color(0xFF4ADE80),
        attentionFg = Color(0xFFFBBF24),
        dangerFg = Color(0xFFF87171),
        doneFg = Color(0xFFC084FC),
    )

val AdbPadEspressoPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFF16110E),
        canvasSubtle = Color(0xFF201915),
        canvasInset = Color(0xFF2B221D),
        borderDefault = Color(0xFF40332B),
        borderMuted = Color(0xFF322721),
        fgDefault = Color(0xFFF2E9E1),
        fgMuted = Color(0xFFA8968A),
        fgSubtle = Color(0xFF827166),
        accentFg = Color(0xFFD98A4E),
        accentEmphasis = Color(0xFFB86E35),
        accentSubtle = Color(0xFF362417),
        successFg = Color(0xFF63BA86),
        attentionFg = Color(0xFFE5B55C),
        dangerFg = Color(0xFFE56B6F),
        doneFg = Color(0xFFC594C5),
    )

val AdbPadSunsetPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFF19121B),
        canvasSubtle = Color(0xFF231926),
        canvasInset = Color(0xFF2F2233),
        borderDefault = Color(0xFF47334D),
        borderMuted = Color(0xFF38273D),
        fgDefault = Color(0xFFF5ECF7),
        fgMuted = Color(0xFFB09AB5),
        fgSubtle = Color(0xFF88728E),
        accentFg = Color(0xFFF97352),
        accentEmphasis = Color(0xFFEA5838),
        accentSubtle = Color(0xFF3B201E),
        successFg = Color(0xFF52CCA0),
        attentionFg = Color(0xFFFBBF24),
        dangerFg = Color(0xFFFB7185),
        doneFg = Color(0xFFD8B4FE),
    )

val AdbPadDraculaPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFF1E1F29),
        canvasSubtle = Color(0xFF282A36),
        canvasInset = Color(0xFF343746),
        borderDefault = Color(0xFF44475A),
        borderMuted = Color(0xFF383A4A),
        fgDefault = Color(0xFFF8F8F2),
        fgMuted = Color(0xFFA6ACCD),
        fgSubtle = Color(0xFF6272A4),
        accentFg = Color(0xFFBD93F9),
        accentEmphasis = Color(0xFF9A6BE8),
        accentSubtle = Color(0xFF2F2845),
        successFg = Color(0xFF50FA7B),
        attentionFg = Color(0xFFF1FA8C),
        dangerFg = Color(0xFFFF5555),
        doneFg = Color(0xFFFF79C6),
    )

val AdbPadNordPalette =
    AdbPadPalette(
        canvasDefault = Color(0xFF242933),
        canvasSubtle = Color(0xFF2E3440),
        canvasInset = Color(0xFF3B4252),
        borderDefault = Color(0xFF4C566A),
        borderMuted = Color(0xFF434C5E),
        fgDefault = Color(0xFFECEFF4),
        fgMuted = Color(0xFFD8DEE9),
        fgSubtle = Color(0xFF9AA5B8),
        accentFg = Color(0xFF88C0D0),
        accentEmphasis = Color(0xFF5E81AC),
        accentSubtle = Color(0xFF2B3B47),
        successFg = Color(0xFFA3BE8C),
        attentionFg = Color(0xFFEBCB8B),
        dangerFg = Color(0xFFBF616A),
        doneFg = Color(0xFFB48EAD),
    )

fun paletteFor(variant: AdbPadThemeVariant): AdbPadPalette =
    when (variant) {
        AdbPadThemeVariant.LIGHT -> AdbPadLightPalette
        AdbPadThemeVariant.DARK -> AdbPadDarkPalette
        AdbPadThemeVariant.FOREST -> AdbPadForestPalette
        AdbPadThemeVariant.SAND -> AdbPadSandPalette
        AdbPadThemeVariant.NIGHT_SEA -> AdbPadNightSeaPalette
        AdbPadThemeVariant.SAKURA -> AdbPadSakuraPalette
        AdbPadThemeVariant.MATCHA -> AdbPadMatchaPalette
        AdbPadThemeVariant.SKY -> AdbPadSkyPalette
        AdbPadThemeVariant.PAPER -> AdbPadPaperPalette
        AdbPadThemeVariant.LAVENDER -> AdbPadLavenderPalette
        AdbPadThemeVariant.MIDNIGHT -> AdbPadMidnightPalette
        AdbPadThemeVariant.ESPRESSO -> AdbPadEspressoPalette
        AdbPadThemeVariant.SUNSET -> AdbPadSunsetPalette
        AdbPadThemeVariant.DRACULA -> AdbPadDraculaPalette
        AdbPadThemeVariant.NORD -> AdbPadNordPalette
    }

val LocalAdbPadPalette = staticCompositionLocalOf { AdbPadDarkPalette }
val LocalAdbPadThemeVariant = staticCompositionLocalOf { AdbPadThemeVariant.DARK }
