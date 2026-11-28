package personal.notes.touch.util

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import androidx.compose.ui.graphics.Color

/**
 * Reading paper theme for PDF pages, applied via GPU [ColorMatrixColorFilter]
 * so tinting incurs zero CPU bitmap allocation or pixel-loop overhead.
 */
enum class PdfReadingTint(val prefValue: String, val label: String) {
    DAY("day", "Day"),
    SEPIA("sepia", "Sepia"),
    NIGHT("night", "Night");

    fun androidColorFilter(): ColorMatrixColorFilter? = when (this) {
        DAY -> null
        SEPIA -> ColorMatrixColorFilter(ColorMatrix(sepiaMatrix()))
        NIGHT -> ColorMatrixColorFilter(ColorMatrix(nightMatrix()))
    }

    fun paperBedColor(): Color = when (this) {
        DAY -> Color.White
        SEPIA -> Color(0xFFF5EBD8)
        NIGHT -> Color(0xFF1E1E22)
    }

    companion object {
        fun fromPref(value: String?): PdfReadingTint =
            entries.firstOrNull { it.prefValue.equals(value, ignoreCase = true) } ?: DAY

        internal fun sepiaMatrix(): FloatArray = floatArrayOf(
            0.96f, 0f, 0f, 0f, 0f,
            0f, 0.91f, 0f, 0f, 0f,
            0f, 0f, 0.82f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )

        internal fun nightMatrix(): FloatArray = floatArrayOf(
            -0.86f, 0f, 0f, 0f, 245f,
            0f, -0.86f, 0f, 0f, 245f,
            0f, 0f, -0.86f, 0f, 248f,
            0f, 0f, 0f, 1f, 0f
        )

        /**
         * Computes the base page width in pixels for PDF Single-Page snap mode.
         * - When [fitWidth] is `true`: fills [availWidthPx] (subject to zoom).
         * - When [fitWidth] is `false`: fits the entire page inside `[availWidthPx x availHeightPx]`.
         */
        fun fitSinglePageWidthPx(
            availWidthPx: Float,
            availHeightPx: Float,
            pageAspect: Float,
            fitWidth: Boolean
        ): Float {
            val w = if (availWidthPx.isFinite() && availWidthPx > 0f) availWidthPx else 1f
            val h = if (availHeightPx.isFinite() && availHeightPx > 0f) availHeightPx else 1f
            val aspect = if (pageAspect.isFinite() && pageAspect > 0.05f) pageAspect else PdfPageGeometry.DEFAULT_ASPECT
            return if (fitWidth) w else minOf(w, h * aspect)
        }
    }
}
