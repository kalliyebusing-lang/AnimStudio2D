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

    // JNI Camadas
    external fun getLayerCount(): Int
    external fun addLayer()
    external fun setActiveLayer(index: Int)
    external fun getActiveLayerIndex(): Int
    external fun toggleLayerVisibility(index: Int): Boolean
    external fun isLayerVisible(index: Int): Boolean

    // JNI Desenho
    private external fun startStroke(x: Float, y: Float, color: Int, width: Float, eraser: Boolean)
    private external fun addPoint(x: Float, y: Float)
    external fun clearCanvas()
    private external fun getStrokeCount(layerIndex: Int): Int
    private external fun getStrokePoints(layerIndex: Int, strokeIndex: Int): FloatArray
    private external fun getStrokeColor(layerIndex: Int, strokeIndex: Int): Int
    private external fun getStrokeWidth(layerIndex: Int, strokeIndex: Int): Float

    // Ferramentas
    var currentColor: Int = Color.BLACK
    var currentWidth: Float = 8f
    var isEraserMode: Boolean = false

    private val paint = Paint().apply {
        style = Paint.Style.STROKE
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val layerCount = getLayerCount()
        for (l in 0 until layerCount) {
            if (!isLayerVisible(l)) continue // Pula camadas escondidas

            val strokeCount = getStrokeCount(l)
            for (i in 0 until strokeCount) {
                val pts = getStrokePoints(l, i)
                if (pts.size >= 2) {
                    paint.color = getStrokeColor(l, i)
                    paint.strokeWidth = getStrokeWidth(l, i)
                    val path = Path()
                    path.moveTo(pts[0], pts[1])
                    var j = 2
                    while (j < pts.size) {
                        path.lineTo(pts[j], pts[j + 1])
                        j += 2
                    }
                    canvas.drawPath(path, paint)
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                startStroke(event.x, event.y, currentColor, currentWidth, isEraserMode)
            }
            MotionEvent.ACTION_MOVE -> {
                addPoint(event.x, event.y)
            }
            MotionEvent.ACTION_UP -> {
                addPoint(event.x, event.y)
            }
        }
        invalidate()
        return true
    }

    fun limparCamadaAtiva() {
        clearCanvas()
        invalidate()
    }
}