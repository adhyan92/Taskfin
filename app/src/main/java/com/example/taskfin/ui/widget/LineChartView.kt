package com.example.taskfin.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View

/** Grafik garis mulus dengan isian gradasi. Latar dan sudut membulat diatur dari XML. */
class LineChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var values: List<Long> = List(7) { 0L }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF006C49.toInt(); style = Paint.Style.STROKE
        strokeWidth = dp(3f); strokeCap = Paint.Cap.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF006C49.toInt() }

    init {
        clipToOutline = true   // supaya isian gradasi ikut sudut membulat
    }

    fun setData(newValues: List<Long>) {
        values = if (newValues.size >= 2) newValues else List(7) { 0L }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val n = values.size
        val w = width.toFloat()
        val h = height.toFloat()
        val top = dp(70f)               // ruang untuk teks "PENGHEMATAN"
        val bottom = h - dp(14f)
        val min = values.min()
        val max = values.max()

        fun x(i: Int) = w * i / (n - 1)
        fun y(v: Long) =
            if (max == min) top + (bottom - top) * 0.6f
            else bottom - (v - min).toFloat() / (max - min) * (bottom - top)

        val path = Path().apply {
            moveTo(x(0), y(values[0]))
            for (i in 1 until n) {
                val cx = (x(i - 1) + x(i)) / 2
                cubicTo(cx, y(values[i - 1]), cx, y(values[i]), x(i), y(values[i]))
            }
        }
        val fill = Path(path).apply {
            lineTo(x(n - 1), h); lineTo(x(0), h); close()
        }
        fillPaint.shader = LinearGradient(
            0f, top, 0f, h, 0x66006C49, 0x00006C49, Shader.TileMode.CLAMP
        )
        canvas.drawPath(fill, fillPaint)
        canvas.drawPath(path, linePaint)

        // titik di nilai tertinggi dan di hari terakhir
        val peak = values.indexOf(max)
        canvas.drawCircle(x(peak), y(values[peak]), dp(4.5f), dotPaint)
        if (peak != n - 1) canvas.drawCircle(x(n - 1), y(values[n - 1]), dp(4.5f), dotPaint)
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density
}