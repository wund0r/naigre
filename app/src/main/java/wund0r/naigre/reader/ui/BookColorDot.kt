// SPDX-License-Identifier: AGPL-3.0-or-later
package wund0r.naigre.reader.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ImageSpan
import wund0r.naigre.reader.theme.UiPalette
import kotlin.math.roundToInt

fun UiPalette.bookDot(context: Context, fill: Int) = GradientDrawable().apply {
    shape = GradientDrawable.OVAL
    setColor(fill)
    val density = context.resources.displayMetrics.density
    if (!isDark) setStroke(density.roundToInt().coerceAtLeast(1), textPrimary)
    val size = (9 * density).roundToInt()
    setBounds(0, 0, size, size)
}

fun UiPalette.bookDotLabel(context: Context, title: String, fill: Int) = SpannableString("●  $title").apply {
    setSpan(ImageSpan(bookDot(context, fill), ImageSpan.ALIGN_BASELINE), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
}
