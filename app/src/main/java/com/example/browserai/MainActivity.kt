package com.example.browserai

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.AutoCompleteTextView
import android.widget.ProgressBar
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.material.bottomappbar.BottomAppBar
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.net.URLEncoder

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView
    private lateinit var etUrl: AutoCompleteTextView
    private lateinit var progress: ProgressBar
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var bottomBar: BottomAppBar
    private lateinit var fabHome: FloatingActionButton

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Views
        webView = findViewById(R.id.webview)
        etUrl = findViewById(R.id.et_url)
        progress = findViewById(R.id.progress)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        bottomBar = findViewById(R.id.bottomBar)
        fabHome = findViewById(R.id.fab_home)

        // WebView settings
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadsImagesAutomatically = true
        webView.settings.useWideViewPort = true
        webView.settings.loadWithOverviewMode = true
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)

        webView.webViewClient = BrowserWebViewClient(progress, etUrl, this)
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                swipeRefresh.isRefreshing = newProgress < 100
                progress.visibility = if (newProgress == 100) View.GONE else View.VISIBLE
                updateNavButtons()
            }
        }

        // Swipe to refresh
        swipeRefresh.setOnRefreshListener { webView.reload() }

        // Home button
        fabHome.setOnClickListener {
            val homeUrl = "https://www.google.com"
            webView.loadUrl(homeUrl)
            etUrl.setText("") // clear search bar
        }

        // BottomBar menu clicks
        bottomBar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_back -> if (webView.canGoBack()) webView.goBack()
                R.id.action_forward -> if (webView.canGoForward()) webView.goForward()
                R.id.action_refresh -> webView.reload()
            }
            updateNavButtons()
            true
        }

        // Tint icons programmatically
        val menu = bottomBar.menu
        menu.findItem(R.id.action_back)?.icon?.setTint(ContextCompat.getColor(this, R.color.purple_500))
        menu.findItem(R.id.action_forward)?.icon?.setTint(ContextCompat.getColor(this, R.color.purple_500))
        menu.findItem(R.id.action_refresh)?.icon?.setTint(ContextCompat.getColor(this, R.color.purple_500))

        // Keyboard "Go" action
        etUrl.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_GO || (event?.keyCode == KeyEvent.KEYCODE_ENTER)) {
                loadFromEditText()
                true
            } else false
        }

        // Back button handling
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) webView.goBack()
                else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
                updateNavButtons()
            }
        })

        // Load homepage
        val homeUrl = "https://www.google.com"
        webView.loadUrl(homeUrl)
        etUrl.setText("")
        updateNavButtons()
    }

    // Load URL or search query
    private fun loadFromEditText() {
        val query = etUrl.text.toString().trim()
        if (query.isEmpty()) return
        val url = if (query.startsWith("http://") || query.startsWith("https://")) {
            query
        } else {
            val encoded = URLEncoder.encode(query, "utf-8")
            "https://www.google.com/search?q=$encoded"
        }
        webView.loadUrl(url)
        etUrl.setText("") // clear search bar after search
    }

    // Update navigation buttons state
    fun updateNavButtons() {
        bottomBar.menu.findItem(R.id.action_back)?.isEnabled = webView.canGoBack()
        bottomBar.menu.findItem(R.id.action_forward)?.isEnabled = webView.canGoForward()
    }
}
