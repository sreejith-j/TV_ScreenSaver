package com.ambient.tv.screensaver.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

/** Draws a legible 5×7 LED-style clock without relying on an installed font. */
class AmbientDotMatrixClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    var text: String = "12:45:00"
        set(value) {
            field = value
            contentDescription = value
            requestLayout()
            invalidate()
        }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val density = resources.displayMetrics.density
    private val dot = 5f * density
    private val gap = 4f * density
    private val charGap = 9f * density
    private val glyphs = mapOf(
        '0' to listOf("11111", "10001", "10011", "10101", "11001", "10001", "11111"),
        '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
        '2' to listOf("11110", "00001", "00001", "11110", "10000", "10000", "11111"),
        '3' to listOf("11110", "00001", "00001", "01110", "00001", "00001", "11110"),
        '4' to listOf("10010", "10010", "10010", "11111", "00010", "00010", "00010"),
        '5' to listOf("11111", "10000", "10000", "11110", "00001", "00001", "11110"),
        '6' to listOf("01111", "10000", "10000", "11110", "10001", "10001", "01110"),
        '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
        '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
        '9' to listOf("01110", "10001", "10001", "01111", "00001", "00001", "11110")
    )

    fun setDotColor(color: Int) { paint.color = color; invalidate() }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val cell = dot + gap
        val desiredWidth = (text.length * (5 * cell - gap) + (text.length - 1).coerceAtLeast(0) * charGap).toInt() + paddingLeft + paddingRight
        val desiredHeight = (7 * cell - gap).toInt() + paddingTop + paddingBottom
        setMeasuredDimension(resolveSize(desiredWidth, widthMeasureSpec), resolveSize(desiredHeight, heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cell = dot + gap
        val charWidth = 5 * cell - gap + charGap
        val total = text.length * charWidth - charGap
        var x0 = (width - total) / 2f + paddingLeft - paddingRight / 2f
        val y0 = (height - (7 * cell - gap)) / 2f + paddingTop - paddingBottom / 2f
        for (char in text) {
            if (char == ':') {
                canvas.drawCircle(x0 + dot / 2, y0 + 2.1f * cell, dot / 2, paint)
                canvas.drawCircle(x0 + dot / 2, y0 + 4.9f * cell, dot / 2, paint)
                x0 += charWidth * 0.6f
            } else {
                glyphs[char]?.forEachIndexed { row, bits ->
                    bits.forEachIndexed { col, bit ->
                        if (bit == '1') canvas.drawCircle(x0 + col * cell + dot / 2, y0 + row * cell + dot / 2, dot / 2, paint)
                    }
                }
                x0 += charWidth
            }
        }
    }
}
