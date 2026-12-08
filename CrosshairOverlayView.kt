package vn.gdqpan.akcheck

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class CrosshairOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var offsetX: Float = 0f
        set(value) { field = value; invalidate() }
    var offsetY: Float = 0f
        set(value) { field = value; invalidate() }

    var detectedCenterX: Float? = null
        set(value) { field = value; invalidate() }
    var detectedCenterY: Float? = null
        set(value) { field = value; invalidate() }
    var ring10RadiusPx: Float = 42f
        set(value) { field = value; invalidate() }

    var showCvOverlay: Boolean = true
        set(value) { field = value; invalidate() }

    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(180, 0, 0, 0)
        strokeWidth = 8f
        style = Paint.Style.STROKE
    }

    private val redPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EF4444")
        strokeWidth = 4.5f
        style = Paint.Style.STROKE
    }

    private val redDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EF4444")
        style = Paint.Style.FILL
    }

    private val cvCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 34, 211, 238)
        strokeWidth = 3f
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
    }

    private val cvDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#22D3EE")
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f + offsetX
        val cy = height / 2f + offsetY
        val arm = 44f
        val gap = 9f

        if (showCvOverlay) {
            val tx = detectedCenterX ?: (width / 2f)
            val ty = detectedCenterY ?: (height / 2f)
            canvas.drawCircle(tx, ty, ring10RadiusPx * 4f, cvCirclePaint)
            canvas.drawCircle(tx, ty, 6f, cvDotPaint)
        }

        canvas.drawLine(cx - arm, cy, cx - gap, cy, outlinePaint)
        canvas.drawLine(cx + gap, cy, cx + arm, cy, outlinePaint)
        canvas.drawLine(cx, cy - arm, cx, cy - gap, outlinePaint)
        canvas.drawLine(cx, cy + gap, cx, cy + arm, outlinePaint)

        canvas.drawLine(cx - arm, cy, cx - gap, cy, redPaint)
        canvas.drawLine(cx + gap, cy, cx + arm, cy, redPaint)
        canvas.drawLine(cx, cy - arm, cx, cy - gap, redPaint)
        canvas.drawLine(cx, cy + gap, cx, cy + arm, redPaint)
        canvas.drawCircle(cx, cy, 4f, redDotPaint)
    }
}
