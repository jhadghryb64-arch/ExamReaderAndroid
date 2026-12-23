package com.example.examreader

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var exmzManager: ExmzManager
    private lateinit var bridge: JsBridgeInterface

    private val openFileLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { handleExmzUri(it) }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        progressBar = findViewById(R.id.progressBar)
        exmzManager = ExmzManager(this)

        bridge = JsBridgeInterface(
            context = this,
            exmzManager = exmzManager,
            onPickFileRequest = {
                runOnUiThread {
                    openFileLauncher.launch(arrayOf("*/*"))
                }
            },
            onOpenActivation = {
                runOnUiThread {
                    webView.loadUrl("file:///android_asset/activation.html")
                }
            },
            onOpenMain = {
                runOnUiThread {
                    webView.loadUrl("file:///android_asset/main.html")
                }
            }
        )

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            cacheMode = WebSettings.LOAD_DEFAULT
            builtInZoomControls = false
            displayZoomControls = false
        }

        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(bridge, "AndroidBridge")

        if (bridge.isActivated()) {
            webView.loadUrl("file:///android_asset/main.html")
        } else {
            webView.loadUrl("file:///android_asset/activation.html")
        }

        handleIncomingIntent(intent)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.let { handleIncomingIntent(it) }
    }

    private fun handleIncomingIntent(intent: Intent) {
        if (Intent.ACTION_VIEW == intent.action) {
            intent.data?.let { handleExmzUri(it) }
        }
    }

    private fun handleExmzUri(uri: Uri) {
        progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val summary = exmzManager.extractFromUri(uri)
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this@MainActivity, "تم تحميل حزمة التقييم بنجاح", Toast.LENGTH_SHORT).show()
                    val escaped = summary.toString().replace("'", "\\'")
                    webView.evaluateJavascript("window.onExmzLoaded && window.onExmzLoaded('$escaped');", null)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this@MainActivity, "خطأ في قراءة الحزمة: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
