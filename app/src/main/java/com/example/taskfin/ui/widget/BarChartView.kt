package com.example.taskfin.ui.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.example.taskfin.R
import kotlin.math.max

/** Grafik batang 7 hari. Batang tertinggi diwarnai gelap. */
class BarChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var values: List<Int> = List(7) { 0 }
    private val labels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    private val font = ResourcesCompat.getFont(context, R.font.inter)
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE4E1F0.toInt(); strokeWidth = dp(1f)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = dp(13f); textAlign = Paint.Align.CENTER
    }
    private val rect = RectF()

    fun setData(newValues: List<Int>) {
        values = if (newValues.size == 7) newValues else List(7) { 0 }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val labelH = dp(32f)
        val baseY = height - labelH
        val slot = width / 7f
        val barW = slot * 0.5f
        val maxV = max(values.max(), 1)
        val highest = if (values.max() > 0) values.indexOf(values.max()) else -1
        val usable = baseY - dp(8f)

        canvas.drawLine(dp(8f), baseY, width - dp(8f), baseY, linePaint)

        values.forEachIndexed { i, v ->
            val h = max(dp(4f), v.toFloat() / maxV * usable)
            val cx = slot * i + slot / 2
            rect.set(cx - barW / 2, baseY - h, cx + barW / 2, baseY)
            barPaint.color = if (i == highest) 0xFF5B4FE9.toInt() else 0xFFDAD6F8.toInt()
            canvas.drawRoundRect(rect, dp(5f), dp(5f), barPaint)

            textPaint.typeface = Typeface.create(font ?: Typeface.DEFAULT, Typeface.BOLD)
            textPaint.color = if (i == highest) 0xFF3525CD.toInt() else 0xFF464555.toInt()
            canvas.drawText(labels[i], cx, baseY + dp(22f), textPaint)
        }
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density
}