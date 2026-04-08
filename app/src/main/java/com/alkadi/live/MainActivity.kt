package com.alkadi.live

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.alkadi.live.databinding.ActivityMainBinding
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private var lastSearchTerm: String = ""

    private val fileChooserLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        filePathCallback?.onReceiveValue(uris)
        filePathCallback = null
    }

    private fun getSavedUrl(): String {
        val prefs = getSharedPreferences("alkadi_prefs", MODE_PRIVATE)
        return prefs.getString("odoo_url", BuildConfig.ODOO_BASE_URL) ?: BuildConfig.ODOO_BASE_URL
    }

    private fun saveUrl(url: String) {
        getSharedPreferences("alkadi_prefs", MODE_PRIVATE)
            .edit().putString("odoo_url", url).apply()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = ""

        binding.btnSearch.setOnClickListener { showSearchDialog() }
        binding.btnRefresh.setOnClickListener { binding.webView.reload() }
        binding.btnSettings.setOnClickListener { showUrlDialog() }

        configureWebView()

        if (savedInstanceState == null) {
            binding.webView.loadUrl(getSavedUrl())
        } else {
            binding.webView.restoreState(savedInstanceState)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.webView.canGoBack()) {
                    binding.webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    private fun showSearchDialog() {
        val input = TextInputEditText(this).apply {
            setText(lastSearchTerm)
            hint = getString(R.string.search_hint)
            setSingleLine()
            inputType = InputType.TYPE_CLASS_TEXT
            setPadding(48, 32, 48, 32)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.search_title)
            .setMessage(R.string.search_message)
            .setView(input)
            .setPositiveButton(R.string.search_find, null)
            .setNeutralButton(R.string.search_next, null)
            .setNegativeButton(R.string.search_previous, null)
            .create()

        dialog.setOnShowListener {
            val findButton: Button = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val nextButton: Button = dialog.getButton(AlertDialog.BUTTON_NEUTRAL)
            val previousButton: Button = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            findButton.setOnClickListener {
                val term = input.text?.toString()?.trim().orEmpty()
                if (term.isNotEmpty()) {
                    lastSearchTerm = term
                    binding.webView.findAllAsync(term)
                    binding.webView.findNext(true)
                }
            }

            nextButton.setOnClickListener {
                val term = input.text?.toString()?.trim().orEmpty()
                if (term.isNotEmpty() && term != lastSearchTerm) {
                    lastSearchTerm = term
                    binding.webView.findAllAsync(term)
                }
                if (lastSearchTerm.isNotEmpty()) {
                    binding.webView.findNext(true)
                }
            }

            previousButton.setOnClickListener {
                val term = input.text?.toString()?.trim().orEmpty()
                if (term.isNotEmpty() && term != lastSearchTerm) {
                    lastSearchTerm = term
                    binding.webView.findAllAsync(term)
                }
                if (lastSearchTerm.isNotEmpty()) {
                    binding.webView.findNext(false)
                }
            }
        }

        dialog.show()
    }

    private fun showUrlDialog() {
        val input = TextInputEditText(this).apply {
            setText(getSavedUrl())
            hint = "https://your-odoo.com/odoo"
            setSingleLine()
            setPadding(48, 32, 48, 32)
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.server_url_title)
            .setMessage(R.string.server_url_message)
            .setView(input)
            .setPositiveButton(R.string.save_reload) { _, _ ->
                val newUrl = input.text?.toString()?.trim() ?: return@setPositiveButton
                if (newUrl.isNotEmpty()) {
                    saveUrl(newUrl)
                    binding.webView.loadUrl(newUrl)
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .setNeutralButton(R.string.reset_default) { _, _ ->
                saveUrl(BuildConfig.ODOO_BASE_URL)
                binding.webView.loadUrl(BuildConfig.ODOO_BASE_URL)
            }
            .show()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        binding.webView.apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            settings.builtInZoomControls = false
            isVerticalScrollBarEnabled = true
            isHorizontalScrollBarEnabled = false
            overScrollMode = WebView.OVER_SCROLL_NEVER
            settings.userAgentString = settings.userAgentString + " AlKadiLive/1.3"

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val url = request?.url?.toString().orEmpty()
                    return when {
                        url.startsWith("http://") || url.startsWith("https://") -> false
                        url.startsWith("mailto:") || url.startsWith("tel:") -> {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            true
                        }
                        else -> false
                    }
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    supportActionBar?.subtitle = getString(R.string.loading)
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    supportActionBar?.subtitle = null
                    clearMatches()
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest?) {
                    request?.grant(request.resources)
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    this@MainActivity.filePathCallback?.onReceiveValue(null)
                    this@MainActivity.filePathCallback = filePathCallback
                    val intent = fileChooserParams?.createIntent() ?: return false
                    fileChooserLauncher.launch(intent)
                    return true
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        binding.webView.saveState(outState)
    }
}
