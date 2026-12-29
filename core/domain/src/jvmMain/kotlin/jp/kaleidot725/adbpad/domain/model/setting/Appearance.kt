package jp.kaleidot725.adbpad.domain.model.setting

enum class Appearance {
    SYSTEM,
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

    val isDarkFixed: Boolean?
        get() =
            when (this) {
                SYSTEM -> null
                LIGHT, SAND, SAKURA, MATCHA, SKY, PAPER, LAVENDER -> false
                DARK, FOREST, NIGHT_SEA, MIDNIGHT, ESPRESSO, SUNSET, DRACULA, NORD -> true
            }
}
