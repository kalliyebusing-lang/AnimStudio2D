package com.animstudio

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var rightPanel: LinearLayout
    private lateinit var timelineArea: LinearLayout
    private lateinit var drawingView: DrawingView
    private var isRightPanelVisible = true
    private var isTimelineVisible = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rightPanel = findViewById(R.id.rightPanel)
        timelineArea = findViewById(R.id.timelineArea)
        drawingView = findViewById(R.id.drawingView)
        val btnToggleRight = findViewById<ImageButton>(R.id.btnToggleRightPanel)
        val btnToggleTimeline = findViewById<ImageButton>(R.id.btnToggleTimeline)
        val btnLimpar = findViewById<Button>(R.id.btnLimpar)
        val btnPincel = findViewById<ImageButton>(R.id.btnPincel)
        val btnBorracha = findViewById<ImageButton>(R.id.btnBorracha)

        // Garante que o pincel começa preto
        drawingView.currentColor = Color.BLACK

        // Toggle Painel Direito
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

        // Toggle Timeline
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

        // Botão Limpar Tela
        btnLimpar.setOnClickListener {
            drawingView.limparTela()
        }

        // Ferramentas: Pincel e Borracha
        btnPincel.setOnClickListener {
            drawingView.isEraserMode = false
            // Destaque visual do botão ativo
            btnPincel.setColorFilter(Color.WHITE)
            btnBorracha.setColorFilter(Color.parseColor("#FF5252"))
        }

        btnBorracha.setOnClickListener {
            drawingView.isEraserMode = true
            btnBorracha.setColorFilter(Color.WHITE)
            btnPincel.setColorFilter(Color.WHITE)
        }

        // Paleta de Cores
        findViewById<View>(R.id.colorBlack).setOnClickListener { 
            drawingView.currentColor = Color.BLACK
            drawingView.isEraserMode = false
        }
        findViewById<View>(R.id.colorWhite).setOnClickListener { 
            drawingView.currentColor = Color.WHITE
            drawingView.isEraserMode = false
        }
        findViewById<View>(R.id.colorRed).setOnClickListener { 
            drawingView.currentColor = Color.RED
            drawingView.isEraserMode = false
        }
        findViewById<View>(R.id.colorGreen).setOnClickListener { 
            drawingView.currentColor = Color.GREEN
            drawingView.isEraserMode = false
        }
        findViewById<View>(R.id.colorBlue).setOnClickListener { 
            drawingView.currentColor = Color.BLUE
            drawingView.isEraserMode = false
        }
        findViewById<View>(R.id.colorYellow).setOnClickListener { 
            drawingView.currentColor = Color.YELLOW
            drawingView.isEraserMode = false
        }
    }
}