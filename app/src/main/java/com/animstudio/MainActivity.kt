package com.animstudio

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var rightPanel: LinearLayout
    private lateinit var timelineArea: LinearLayout
    private lateinit var drawingView: DrawingView
    private lateinit var layerListContainer: LinearLayout
    private var isRightPanelVisible = true
    private var isTimelineVisible = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rightPanel = findViewById(R.id.rightPanel)
        timelineArea = findViewById(R.id.timelineArea)
        drawingView = findViewById(R.id.drawingView)
        layerListContainer = findViewById(R.id.layerListContainer)
        
        val btnToggleRight = findViewById<ImageButton>(R.id.btnToggleRightPanel)
        val btnToggleTimeline = findViewById<ImageButton>(R.id.btnToggleTimeline)
        val btnLimpar = findViewById<Button>(R.id.btnLimpar)
        val btnAddLayer = findViewById<Button>(R.id.btnAddLayer)
        val btnPincel = findViewById<ImageButton>(R.id.btnPincel)
        val btnBorracha = findViewById<ImageButton>(R.id.btnBorracha)

        drawingView.currentColor = Color.BLACK
        updateLayerUI()

        btnToggleRight.setOnClickListener {
            if (isRightPanelVisible) {
                rightPanel.visibility = View.GONE
                isRightPanelVisible = false
            } else {
                rightPanel.visibility = View.VISIBLE
                isRightPanelVisible = true
            }
            drawingView.invalidate()
        }

        btnToggleTimeline.setOnClickListener {
            if (isTimelineVisible) {
                val params = timelineArea.layoutParams
                params.height = 40 * resources.displayMetrics.density.toInt()
                timelineArea.layoutParams = params
                isTimelineVisible = false
            } else {
                val params = timelineArea.layoutParams
                params.height = 120 * resources.displayMetrics.density.toInt()
                timelineArea.layoutParams = params
                isTimelineVisible = true
            }
            drawingView.invalidate()
        }

        // AQUI ESTAVA O ERRO (linha 65), agora chama a função correta
        btnLimpar.setOnClickListener { drawingView.limparCamadaAtiva() }

        btnAddLayer.setOnClickListener {
            drawingView.addLayer()
            updateLayerUI()
        }

        btnPincel.setOnClickListener {
            drawingView.isEraserMode = false
            btnPincel.setColorFilter(Color.WHITE)
            btnBorracha.setColorFilter(Color.parseColor("#FF5252"))
        }

        btnBorracha.setOnClickListener {
            drawingView.isEraserMode = true
            btnBorracha.setColorFilter(Color.WHITE)
            btnPincel.setColorFilter(Color.WHITE)
        }

        findViewById<View>(R.id.colorBlack).setOnClickListener { setColor(Color.BLACK) }
        findViewById<View>(R.id.colorWhite).setOnClickListener { setColor(Color.WHITE) }
        findViewById<View>(R.id.colorRed).setOnClickListener { setColor(Color.RED) }
        findViewById<View>(R.id.colorGreen).setOnClickListener { setColor(Color.GREEN) }
        findViewById<View>(R.id.colorBlue).setOnClickListener { setColor(Color.BLUE) }
        findViewById<View>(R.id.colorYellow).setOnClickListener { setColor(Color.YELLOW) }
    }

    private fun setColor(color: Int) {
        drawingView.currentColor = color
        drawingView.isEraserMode = false
    }

    private fun updateLayerUI() {
        layerListContainer.removeAllViews()
        val count = drawingView.getLayerCount()
        val activeIndex = drawingView.getActiveLayerIndex()

        for (i in (0 until count).reversed()) {
            val layerView = LayoutInflater.from(this).inflate(R.layout.item_layer, layerListContainer, false)
            val tvName = layerView.findViewById<TextView>(R.id.tvLayerName)
            val btnVisibility = layerView.findViewById<ImageButton>(R.id.btnLayerVisibility)

            tvName.text = "Camada ${i + 1}"

            if (drawingView.isLayerVisible(i)) {
                btnVisibility.setImageResource(android.R.drawable.ic_menu_view)
                btnVisibility.setColorFilter(Color.WHITE)
            } else {
                btnVisibility.setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
                btnVisibility.setColorFilter(Color.GRAY)
            }

            if (i == activeIndex) {
                layerView.setBackgroundColor(Color.parseColor("#444444"))
            }

            layerView.setOnClickListener {
                drawingView.setActiveLayer(i)
                updateLayerUI()
            }

            btnVisibility.setOnClickListener {
                drawingView.toggleLayerVisibility(i)
                drawingView.invalidate()
                updateLayerUI()
            }

            layerListContainer.addView(layerView)
        }
    }
}