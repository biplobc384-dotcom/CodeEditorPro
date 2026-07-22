package com.arifur.codeeditorpro

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.webkit.*
import androidx.appcompat.app.AppCompatActivity
import androidx.documentfile.provider.DocumentFile
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewAssetLoader.PathHandler
import com.arifur.codeeditorpro.databinding.ActivityPreviewBinding
import java.io.InputStream

class PreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPreviewBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupWebView()
        loadContent()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbarPreview)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarPreview.setNavigationOnClickListener { finish() }
    }

    private fun setupWebView() {
        binding.webView.settings.apply {
            javaScriptEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            }
        }
        WebView.setWebContentsDebuggingEnabled(true)
    }

    private fun loadContent() {
        val htmlCode = intent.getStringExtra("html_code") ?: ""
        val baseUriString = intent.getStringExtra("base_uri")
        val baseUri = baseUriString?.let { Uri.parse(it) }

        val assetLoader = WebViewAssetLoader.Builder()
            .setDomain("appassets.androidplatform.net")
            .addPathHandler("/local_files/", object : PathHandler {
                override fun handle(path: String): WebResourceResponse? {
                    if (baseUri == null) return null
                    return try {
                        val parentDir = if (baseUri.scheme == "content") {
                            DocumentFile.fromTreeUri(this@PreviewActivity, baseUri)
                        } else {
                            DocumentFile.fromFile(java.io.File(baseUri.path!!))
                        }
                        
                        val file = findFileRecursively(parentDir, path)
                        file?.let { WebResourceResponse(it.type ?: "application/octet-stream", null, contentResolver.openInputStream(it.uri)) }
                    } catch (e: Exception) {
                        Log.e("PreviewActivity", "Error loading asset: $path", e)
                        null
                    }
                }
            })
            .build()

        binding.webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                return assetLoader.shouldInterceptRequest(request!!.url)
            }

            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                Log.e("PreviewActivity", "Error loading ${request?.url}: ${error?.description}")
            }
        }

        binding.webView.webChromeClient = object : WebChromeClient() {
            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                Log.d("PreviewActivity", "Console: ${consoleMessage?.message()}")
                return true
            }
        }

        val virtualBaseUrl = "https://appassets.androidplatform.net/local_files/"
        binding.webView.loadDataWithBaseURL(virtualBaseUrl, htmlCode, "text/html", "UTF-8", null)
    }

    private fun findFileRecursively(parent: DocumentFile?, path: String): DocumentFile? {
        var current: DocumentFile? = parent ?: return null
        path.split("/").filter { it.isNotEmpty() }.forEach { part ->
            current = current?.findFile(part) ?: return null
        }
        return current
    }
}
