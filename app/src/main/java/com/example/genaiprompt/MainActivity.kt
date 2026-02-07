package com.example.genaiprompt

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var checkButton: Button
    private lateinit var downloadButton: Button
    private lateinit var openPromptButton: Button
    private lateinit var generativeModel: GenerativeModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        statusText = findViewById(R.id.statusText)
        checkButton = findViewById(R.id.checkButton)
        downloadButton = findViewById(R.id.downloadButton)
        openPromptButton = findViewById(R.id.openPromptButton)

        generativeModel = Generation.getClient()

        checkButton.setOnClickListener { checkModelStatus() }
        downloadButton.setOnClickListener { downloadModel() }
        openPromptButton.setOnClickListener {
            startActivity(Intent(this, PromptActivity::class.java))
        }
    }

    private fun checkModelStatus() {
        statusText.text = getString(R.string.checking_status)
        lifecycleScope.launch {
            try {
                val status = generativeModel.checkStatus()
                when (status) {
                    FeatureStatus.AVAILABLE -> {
                        statusText.text = getString(R.string.status_available)
                        downloadButton.visibility = View.GONE
                        openPromptButton.visibility = View.VISIBLE
                    }
                    FeatureStatus.DOWNLOADABLE -> {
                        statusText.text = getString(R.string.status_downloadable)
                        downloadButton.visibility = View.VISIBLE
                        openPromptButton.visibility = View.GONE
                    }
                    FeatureStatus.DOWNLOADING -> {
                        statusText.text = getString(R.string.status_downloading)
                        downloadButton.visibility = View.GONE
                        openPromptButton.visibility = View.GONE
                    }
                    FeatureStatus.UNAVAILABLE -> {
                        statusText.text = getString(R.string.status_unavailable)
                        downloadButton.visibility = View.GONE
                        openPromptButton.visibility = View.GONE
                    }
                }
            } catch (e: Exception) {
                statusText.text = getString(R.string.error_check, e.message)
            }
        }
    }

    private fun downloadModel() {
        downloadButton.isEnabled = false
        statusText.text = getString(R.string.download_starting)
        lifecycleScope.launch {
            try {
                var totalBytes = 0L
                generativeModel.download().collect { status ->
                    when (status) {
                        is DownloadStatus.DownloadStarted -> {
                            totalBytes = status.bytesToDownload
                        }
                        is DownloadStatus.DownloadProgress -> {
                            if (totalBytes > 0) {
                                val progress = (status.totalBytesDownloaded * 100 / totalBytes).toInt()
                                statusText.text = getString(R.string.download_progress, progress)
                            }
                        }
                        is DownloadStatus.DownloadCompleted -> {
                            statusText.text = getString(R.string.download_complete)
                            downloadButton.visibility = View.GONE
                            openPromptButton.visibility = View.VISIBLE
                        }
                        is DownloadStatus.DownloadFailed -> {
                            statusText.text = getString(R.string.error_download, status.e.message)
                            downloadButton.isEnabled = true
                        }
                    }
                }
            } catch (e: Exception) {
                statusText.text = getString(R.string.error_download, e.message)
                downloadButton.isEnabled = true
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        generativeModel.close()
    }
}
