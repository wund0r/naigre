// SPDX-License-Identifier: AGPL-3.0-or-later

package wund0r.naigre.reader.markdown

import android.os.Build
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.view.View
import wund0r.naigre.reader.theme.UiPalette

/** Immutable spans can be shared by the primary/reference views and background parsers. */
class WikiLinkSpan(val spec: WikiLinkSpec, private val palette: UiPalette) : ClickableSpan() {
    interface Host {
        fun openWikiLink(spec: WikiLinkSpec)
    }

    override fun onClick(widget: View) { (widget as? Host)?.openWikiLink(spec) }
    override fun updateDrawState(ds: TextPaint) = palette.styleMarkdownLink(ds)
}

internal fun UiPalette.styleMarkdownLink(paint: TextPaint) {
    paint.color = accentText
    paint.isUnderlineText = true
    if (!isDark) {
        if (Build.VERSION.SDK_INT >= 29) {
            paint.isUnderlineText = false
            paint.underlineColor = accent
            paint.underlineThickness = paint.density.coerceAtLeast(1f)
        } else {
            // Older Android exposes a single color for the glyph and its underline.
            if (paint.bgColor == 0) paint.bgColor = searchHighlight
        }
    }
}
