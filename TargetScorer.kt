package vn.gdqpan.akcheck

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min

data class ShotEvaluation(
    val score: Int,
    val targetCenterX: Float,
    val targetCenterY: Float,
    val ring10Radius: Float,
    val directionHint: String,
    val annotatedSnapshot: Bitmap
)

object TargetScorer {

    fun evaluate(
        frame: Bitmap,
        crossX: Float,
        crossY: Float,
        zoom: Float
    ): ShotEvaluation {
        val w = frame.width
        val h = frame.height

        val roiLeft = (w * 0.15f).toInt()
        val roiRight = (w * 0.85f).toInt()
        val roiTop = (h * 0.15f).toInt()
        val roiBottom = (h * 0.85f).toInt()
        val step = 3

        var sumX = 0.0
        var sumY = 0.0
        var count = 0
        var minX = roiRight
        var maxX = roiLeft

        for (y in roiTop until roiBottom step step) {
            for (x in roiLeft until roiRight step step) {
                val px = frame.getPixel(x, y)
                val lum = (0.299 * Color.red(px) + 0.587 * Color.green(px) + 0.114 * Color.blue(px))
                if (lum < 85.0) {
                    sumX += x
                    sumY += y
                    count++
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                }
            }
        }

        val targetCx: Float
        val targetCy: Float
        val ring10R: Float

        if (count > 80 && (maxX - minX) > w * 0.12f) {
            targetCx = (sumX / count).toFloat()
            targetCy = (sumY / count).toFloat()
            val estWidth = (maxX - minX).toFloat()
            ring10R = (estWidth * 0.125f).coerceIn(14f, min(w, h) * 0.18f)
        } else {
            targetCx = w / 2f
            targetCy = h / 2f
            ring10R = min(w, h) * 0.06f * zoom
        }

        val dx = crossX - targetCx
        val dy = crossY - targetCy
        val distInR = hypot(dx.toDouble(), dy.toDouble()).toFloat() / ring10R

        val score = when {
            distInR <= 1.0f -> 10
            distInR <= 2.0f -> 9
            distInR <= 3.0f -> 8
            distInR <= 4.0f -> 7
            distInR <= 5.0f -> 6
            distInR <= 6.0f -> 5
            else -> 0
        }

        val hint = if (score == 10) {
            "Đường ngắm chuẩn xác"
        } else {
            val vert = if (abs(dy) > ring10R * 0.45f) (if (dy < 0) "trên" else "dưới") else ""
            val horiz = if (abs(dx) > ring10R * 0.45f) (if (dx < 0) "trái" else "phải") else ""
            val dir = listOf(vert, horiz).filter { it.isNotEmpty() }.joinToString(" - ")
            if (score == 0) "Trượt bia ($dir)" else "Lệch $dir"
        }

        val snap = frame.copy(Bitmap.Config.ARGB_8888, true)
        val c = Canvas(snap)
        val dotFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EF4444")
            style = Paint.Style.FILL
        }
        val dotStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FEF08A")
            strokeWidth = 4f
            style = Paint.Style.STROKE
        }
        c.drawCircle(crossX.coerceIn(10f, w - 10f), crossY.coerceIn(10f, h - 10f), 11f, dotFill)
        c.drawCircle(crossX.coerceIn(10f, w - 10f), crossY.coerceIn(10f, h - 10f), 11f, dotStroke)

        return ShotEvaluation(score, targetCx, targetCy, ring10R, hint, snap)
    }
}
