// SPDX-License-Identifier: AGPL-3.0-or-later

package wund0r.naigre.reader.table

import wund0r.naigre.reader.R

sealed interface BookColor {
    /** Keep a usable RGB value in the catalog for readers that predate named presets. */
    val catalogRgb: Int

    data class Custom(override val catalogRgb: Int) : BookColor

    enum class Preset(
        val labelRes: Int,
        override val catalogRgb: Int,
        val darkResource: Int,
        val lightResource: Int,
    ) : BookColor {
        // Enum names and catalogRgb are persisted identifiers from earlier releases.
        BLUE(R.string.color_blue, 0xff79a7d3.toInt(), R.color.mocha_blue, R.color.latte_blue),
        CORAL(R.string.color_peach, 0xffd08b73.toInt(), R.color.mocha_peach, R.color.latte_peach),
        GREEN(R.string.color_green, 0xff82b39a.toInt(), R.color.mocha_green, R.color.latte_green),
        VIOLET(R.string.color_mauve, 0xffb397d6.toInt(), R.color.mocha_mauve, R.color.latte_mauve),
        AMBER(R.string.color_yellow, 0xffd1ad64.toInt(), R.color.mocha_yellow, R.color.latte_yellow),
        TEAL(R.string.color_teal, 0xff70b4bb.toInt(), R.color.mocha_teal, R.color.latte_teal),
        ROSE(R.string.color_pink, 0xffc383a1.toInt(), R.color.mocha_pink, R.color.latte_pink),
        RED(R.string.color_red, 0xfff38ba8.toInt(), R.color.mocha_red, R.color.latte_red),
        OLIVE(R.string.color_olive, 0xff9aa86e.toInt(), R.color.naigre_legacy_olive_dark, R.color.naigre_legacy_olive_light);

        companion object {
            val available = entries.filter { it != OLIVE }

            fun nextForImport(used: Set<BookColor>, fallbackIndex: Int): Preset =
                available.firstOrNull { it !in used } ?: available[fallbackIndex.mod(available.size)]
        }
    }

    companion object {
        fun fromCatalog(rgb: Int, preset: String?): BookColor {
            val known = if (preset == null) {
                Preset.entries.find { it != Preset.RED && it.catalogRgb == rgb }
            } else {
                Preset.entries.find { it.name == preset }
            }
            return known ?: Custom(rgb)
        }
    }
}
