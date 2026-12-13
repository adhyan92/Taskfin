package com.example.taskfin.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

/** Cincin persentase. Teks di tengah dipasang dari XML. */
class DonutView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var percent = 0
    private val stroke = dp(14f)
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE4E1F0.toInt(); style = Paint.Style.STROKE; strokeWidth = stroke
    }
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF3525CD.toInt(); style = Paint.Style.STROKE; strokeWidth = stroke
    }
    private val rect = RectF()

    fun setPercent(value: Int, color: Int) {
        percent = value.coerceIn(0, 100)
        arcPaint.color = color
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val size = min(width, height).toFloat()
        val left = (width - size) / 2 + stroke / 2
        val top = (height - size) / 2 + stroke / 2
        rect.set(left, top, left + size - stroke, top + size - stroke)
        canvas.drawArc(rect, 0f, 360f, false, trackPaint)
        if (percent > 0) canvas.drawArc(rect, -90f, 360f * percent / 100f, false, arcPaint)
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density
}