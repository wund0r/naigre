// SPDX-License-Identifier: AGPL-3.0-or-later
package wund0r.naigre.reader.theme

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.os.Build
import android.text.TextPaint
import android.text.style.ClickableSpan
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import wund0r.naigre.reader.R
import wund0r.naigre.reader.markdown.MarkdownEngine
import wund0r.naigre.reader.table.BookColor
import wund0r.naigre.reader.ui.bookDot

@RunWith(AndroidJUnit4::class)
class TealPaletteTest {
    private val context: Context get() = ApplicationProvider.getApplicationContext()

    private fun contrast(a: Int, b: Int): Double {
        val first = Color.luminance(a) + 0.05
        val second = Color.luminance(b) + 0.05
        return maxOf(first, second) / minOf(first, second)
    }

    @Test fun bookSwatchesRenderExactFillsAndDistinctEdgesInBothThemes() {
        val mocha = listOf("89B4FA", "FAB387", "A6E3A1", "CBA6F7", "F9E2AF", "94E2D5", "F5C2E7", "F38BA8")
        val latte = listOf("1E66F5", "FE640B", "40A02B", "8839EF", "DF8E1D", "179299", "EA76CB", "D20F39")
        for (mode in listOf(ReaderThemeMode.DARK, ReaderThemeMode.LIGHT)) {
            val palette = UiPalette.resolve(context, mode)
            val expected = if (palette.isDark) mocha else latte
            assertEquals(expected.size, BookColor.Preset.available.size)
            for ((i, preset) in BookColor.Preset.available.withIndex()) {
                val fill = Color.parseColor("#" + expected[i])
                assertEquals(fill, palette.bookColor(preset))
                val dot = palette.bookDot(context, fill)
                val size = dot.bounds.width()
                val image = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                for (bg in listOf(palette.surface, palette.surfaceRaised, palette.surfaceSelected)) {
                    image.eraseColor(bg)
                    dot.draw(Canvas(image))
                    assertEquals(fill, image.getPixel(size / 2, size / 2))
                    val edge = (0..size / 2).maxOf { contrast(image.getPixel(it, size / 2), bg) }
                    assertTrue("$mode $preset edge contrast $edge", edge >= 4.5)
                    assertTrue(contrast(palette.textSecondary, bg) >= 4.5)
                }
                image.recycle()
            }
            assertTrue(contrast(palette.accentText, palette.background) >= 4.5)
            assertTrue(contrast(palette.error, palette.background) >= 4.5)
            assertTrue(contrast(palette.onAccent, palette.selectedFill) >= 4.5)
            assertTrue(contrast(palette.onSearchHighlight, palette.searchHighlight) >= 4.5)
        }
    }

    @Test fun markdownHeadingsAndOrdinaryLinksUseTheSelectedReaderFlavor() {
        for (mode in listOf(ReaderThemeMode.DARK, ReaderThemeMode.LIGHT)) {
            val palette = UiPalette.resolve(context, mode)
            val rendered = MarkdownEngine(context, palette)
                .parse("# [[guide.pdf#page=2|Section]]\n\n[Obsidian](https://obsidian.md/)").rendered
            val links = rendered.getSpans(0, rendered.length, ClickableSpan::class.java)
            assertEquals(2, links.size)
            for (link in links) {
                val paint = TextPaint().also(link::updateDrawState)
                assertEquals(palette.accentText, paint.color)
                if (!palette.isDark && Build.VERSION.SDK_INT >= 29) {
                    assertEquals(palette.accent, paint.underlineColor)
                    assertTrue(paint.underlineThickness > 0)
                } else {
                    assertTrue(paint.isUnderlineText)
                }
            }
        }
    }

    @Test fun regularAndRoundLauncherIconsRenderBothSystemVariants() {
        for (mode in listOf(Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_YES)) {
            val configuration = Configuration(context.resources.configuration).apply {
                uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or mode
            }
            val themed = context.createConfigurationContext(configuration)
            val isDark = mode == Configuration.UI_MODE_NIGHT_YES
            assertEquals(isDark, UiPalette.resolve(themed, ReaderThemeMode.SYSTEM).isDark)
            for (id in listOf(R.mipmap.ic_naigre_launcher, R.mipmap.ic_naigre_launcher_round)) {
                val icon = themed.getDrawable(id) as AdaptiveIconDrawable
                val image = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888)
                icon.setBounds(0, 0, image.width, image.height)
                icon.draw(Canvas(image))
                val pixels = IntArray(image.width * image.height)
                image.getPixels(pixels, 0, image.width, 0, 0, image.width, image.height)
                image.recycle()
                val background = if (isDark) 0xff1e1e2e.toInt() else 0xffeff1f5.toInt()
                val books = if (isDark) 0xffcdd6f4.toInt() else 0xff4c4f69.toInt()
                val teal = if (isDark) 0xff94e2d5.toInt() else 0xff179299.toInt()
                assertTrue("Background in mode $mode", pixels.count { it == background } > pixels.count { it == books })
                assertTrue("Books and lens in mode $mode", books in pixels && teal in pixels)
            }
        }
    }
}
