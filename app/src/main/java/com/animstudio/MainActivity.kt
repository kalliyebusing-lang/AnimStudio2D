package com.animstudio

import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var rightPanel: LinearLayout
    private lateinit var timelineArea: LinearLayout
    private var isRightPanelVisible = true
    private var isTimelineVisible = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        rightPanel = findViewById(R.id.rightPanel)
        timelineArea = findViewById(R.id.timelineArea)
        val btnToggleRight = findViewById<ImageButton>(R.id.btnToggleRightPanel)
        val btnToggleTimeline = findViewById<ImageButton>(R.id.btnToggleTimeline)

        // Botão para esconder/mostrar o painel da direita
        btnToggleRight.setOnClickListener {
            if (isRightPanelVisible) {
                rightPanel.visibility = View.GONE
                isRightPanelVisible = false
            } else {
                rightPanel.visibility = View.VISIBLE
                isRightPanelVisible = true
            }
            // Força a tela de desenho a atualizar o tamanho
            findViewById<DrawingView>(R.id.drawingView).invalidate()
        }

        // Botão para esconder/mostrar a timeline
        btnToggleTimeline.setOnClickListener {
            if (isTimelineVisible) {
                // Reduz a altura para 40dp
                val params = timelineArea.layoutParams
                params.height = 40 * resources.displayMetrics.density.toInt()
                timelineArea.layoutParams = params
                isTimelineVisible = false
            } else {
                // Volta a altura para 120dp
                val params = timelineArea.layoutParams
                params.height = 120 * resources.displayMetrics.density.toInt()
                timelineArea.layoutParams = params
                isTimelineVisible = true
            }
            findViewById<DrawingView>(R.id.drawingView).invalidate()
        }
    }
}