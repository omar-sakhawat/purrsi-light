package dev.purrsi.gram.core.domain.model

/**
 * The launcher icons the app offers (the owner's 2026-12-24 order, alternate app icons): the plane on its usual
 * background ([Default]) and four more, each a color pair of its own. [id] names the choice in code and in the
 * launcher alias the app enables for it; nothing about it leaves the device.
 */
enum class AppIcon(
    val id: String,
) {
    Default("default"),
    Gold("gold"),
    Green("green"),
    Purple("purple"),
    Night("night"),
}
