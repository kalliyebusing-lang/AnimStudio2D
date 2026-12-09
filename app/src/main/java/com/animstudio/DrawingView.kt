package com.animstudio

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class DrawingView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        init { System.loadLibrary("animstudio") }
    }

    private external fun addPoint(x: Float, y: Float)
    private external fun clearCanvas()
    private external fun getPoints(): FloatArray

    private val paint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 8f
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pts = getPoints()
        if (pts.size >= 4) {
            val path = Path()
            path.moveTo(pts[0], pts[1])
            var i = 2
            while (i < pts.size) {
                path.lineTo(pts[i], pts[i + 1])
                i += 2
            }
            canvas.drawPath(path, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                clearCanvas()
                addPoint(event.x, event.y)
            }
            MotionEvent.ACTION_MOVE -> {
                addPoint(event.x, event.y)
            }
            MotionEvent.ACTION_UP -> {
                addPoint(event.x, event.y)
            }
        }
        invalidate() // Manda o Android redesenhar a tela
        return true
    }
}