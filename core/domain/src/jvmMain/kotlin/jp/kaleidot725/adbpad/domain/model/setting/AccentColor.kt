package jp.kaleidot725.adbpad.domain.model.setting

enum class AccentColor(
    val lightColorHex: Long,
    val darkColorHex: Long,
) {
    BLUE(0xFF2563EB, 0xFF60A5FA),
    PURPLE(0xFF7C3AED, 0xFFA78BFA),
    GREEN(0xFF059669, 0xFF34D399),
    ORANGE(0xFFD97706, 0xFFFBBF24),
    RED(0xFFDC2626, 0xFFF87171),
    TEAL(0xFF0D9488, 0xFF2DD4BF),
    INDIGO(0xFF4F46E5, 0xFF818CF8),
    MONO(0xFF18181B, 0xFFF4F4F5),
}
