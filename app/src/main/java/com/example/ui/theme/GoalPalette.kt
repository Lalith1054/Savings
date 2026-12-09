package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class GoalPalette(
    val key: String,
    val label: String,
    val containerLight: Color,
    val accentLight: Color,
    val containerDark: Color,
    val accentDark: Color,
) {
    BLUSH_PINK(
        key = "blush_pink",
        label = "Blush",
        containerLight = PastelPinkLight,
        accentLight = PastelPinkAccentLight,
        containerDark = PastelPinkDark,
        accentDark = PastelPinkAccentDark,
    ),
    SOFT_LAVENDER(
        key = "soft_lavender",
        label = "Lavender",
        containerLight = PastelLavenderLight,
        accentLight = PastelLavenderAccentLight,
        containerDark = PastelLavenderDark,
        accentDark = PastelLavenderAccentDark,
    ),
    MATCHA_MINT(
        key = "matcha_mint",
        label = "Matcha",
        containerLight = PastelMatchaLight,
        accentLight = PastelMatchaAccentLight,
        containerDark = PastelMatchaDark,
        accentDark = PastelMatchaAccentDark,
    ),
    WARM_PEACH(
        key = "warm_peach",
        label = "Peach",
        containerLight = PastelPeachLight,
        accentLight = PastelPeachAccentLight,
        containerDark = PastelPeachDark,
        accentDark = PastelPeachAccentDark,
    ),
    SKY_MIST(
        key = "sky_mist",
        label = "Sky",
        containerLight = PastelSkyLight,
        accentLight = PastelSkyAccentLight,
        containerDark = PastelSkyDark,
        accentDark = PastelSkyAccentDark,
    ),
    BUTTERCREAM(
        key = "buttercream",
        label = "Butter",
        containerLight = PastelButterLight,
        accentLight = PastelButterAccentLight,
        containerDark = PastelButterDark,
        accentDark = PastelButterAccentDark,
    ),
    CORAL_ROSE(
        key = "coral_rose",
        label = "Rose",
        containerLight = PastelRoseLight,
        accentLight = PastelRoseAccentLight,
        containerDark = PastelRoseDark,
        accentDark = PastelRoseAccentDark,
    ),
    SEAFOAM(
        key = "seafoam",
        label = "Seafoam",
        containerLight = PastelSeafoamLight,
        accentLight = PastelSeafoamAccentLight,
        containerDark = PastelSeafoamDark,
        accentDark = PastelSeafoamAccentDark,
    ),
    PERIWINKLE(
        key = "periwinkle",
        label = "Periwinkle",
        containerLight = PastelPeriwinkleLight,
        accentLight = PastelPeriwinkleAccentLight,
        containerDark = PastelPeriwinkleDark,
        accentDark = PastelPeriwinkleAccentDark,
    ),
    SOFT_LILAC(
        key = "soft_lilac",
        label = "Lilac",
        containerLight = PastelLilacLight,
        accentLight = PastelLilacAccentLight,
        containerDark = PastelLilacDark,
        accentDark = PastelLilacAccentDark,
    ),
    PISTACHIO(
        key = "pistachio",
        label = "Pistachio",
        containerLight = PastelPistachioLight,
        accentLight = PastelPistachioAccentLight,
        containerDark = PastelPistachioDark,
        accentDark = PastelPistachioAccentDark,
    ),
    WARM_SAND(
        key = "warm_sand",
        label = "Sand",
        containerLight = PastelSandLight,
        accentLight = PastelSandAccentLight,
        containerDark = PastelSandDark,
        accentDark = PastelSandAccentDark,
    );

    fun containerColor(isDark: Boolean): Color = if (isDark) containerDark else containerLight

    fun accentColor(isDark: Boolean): Color = if (isDark) accentDark else accentLight

    fun contentColor(isDark: Boolean): Color = if (isDark) CrispOffWhite else ObsidianInk

    companion object {
        fun fromKey(key: String): GoalPalette =
            entries.firstOrNull { it.key == key } ?: BLUSH_PINK

        /**
         * Returns the first palette color not currently used by any goal.
         * If all colors are already in use, returns the least-used color.
         */
        fun firstUnused(usedKeys: Collection<String>): GoalPalette {
            val counts = usedKeys.groupingBy { it }.eachCount()
            return entries.firstOrNull { it.key !in counts }
                ?: entries.minBy { counts[it.key] ?: 0 }
        }
    }
}
