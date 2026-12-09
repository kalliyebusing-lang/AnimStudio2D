package com.animstudio

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // Carrega a biblioteca nativa C++
    companion object {
        init {
            System.loadLibrary("animstudio")
        }
    }

    // Declaração da função JNI
    private external fun stringFromJNI(): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Testa a comunicação com o C++
        val textView = findViewById<TextView>(R.id.jniTextView)
        textView.text = stringFromJNI()
    }
}