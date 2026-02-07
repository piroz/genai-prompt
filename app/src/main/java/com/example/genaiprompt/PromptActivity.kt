package com.example.genaiprompt

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import kotlinx.coroutines.launch

class PromptActivity : AppCompatActivity() {

    private lateinit var promptInput: EditText
    private lateinit var sendButton: Button
    private lateinit var streamingSwitch: SwitchMaterial
    private lateinit var responseText: TextView
    private lateinit var generativeModel: GenerativeModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_prompt)

        promptInput = findViewById(R.id.promptInput)
        sendButton = findViewById(R.id.sendButton)
        streamingSwitch = findViewById(R.id.streamingSwitch)
        responseText = findViewById(R.id.responseText)

        generativeModel = Generation.getClient()

        sendButton.setOnClickListener { sendPrompt() }
    }

    private fun sendPrompt() {
        val text = promptInput.text.toString().trim()
        if (text.isEmpty()) return

        sendButton.isEnabled = false
        responseText.text = getString(R.string.generating)

        lifecycleScope.launch {
            try {
                if (streamingSwitch.isChecked) {
                    responseText.text = ""
                    generativeModel.generateContentStream(text).collect { chunk ->
                        responseText.append(chunk.candidates[0].text)
                    }
                } else {
                    val response = generativeModel.generateContent(text)
                    responseText.text = response.candidates[0].text
                }
            } catch (e: Exception) {
                responseText.text = getString(R.string.error_generate, e.message)
            } finally {
                sendButton.isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        generativeModel.close()
    }
}
