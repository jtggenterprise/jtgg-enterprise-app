package com.jtggenterprise.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * JTGG ENTERPRISE v1.0 — native shell, three tabs:
 *  0 Hub    — the live Hub web app in a WebView
 *  1 Music  — the live music platform in a WebView
 *  2 About  — the Mission, live service status, and links (native)
 * JTGG links stay inside the app's WebViews; anything else opens in the browser.
 */
class MainActivity : Activity() {

    private lateinit var webHub: WebView
    private lateinit var webMusic: WebView
    private lateinit var aboutView: View
    private lateinit var offlineView: TextView
    private lateinit var navHub: Button
    private lateinit var navMusic: Button
    private lateinit var navAbout: Button
    private lateinit var lastChecked: TextView

    private var currentTab = 0
    private var hubLoaded = false
    private var musicLoaded = false
    private val rowViews = mutableMapOf<String, Pair<ImageView, TextView>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webHub = findViewById(R.id.web_hub)
        webMusic = findViewById(R.id.web_music)
        aboutView = findViewById(R.id.scroll_about)
        offlineView = findViewById(R.id.offline_view)
        navHub = findViewById(R.id.nav_hub)
        navMusic = findViewById(R.id.nav_music)
        navAbout = findViewById(R.id.nav_about)
        lastChecked = findViewById(R.id.last_checked)

        setupWebView(webHub)
        setupWebView(webMusic)

        navHub.setOnClickListener { showTab(0) }
        navMusic.setOnClickListener { showTab(1) }
        navAbout.setOnClickListener { showTab(2) }

        // Service rows in the About tab: dot + status per service, tap opens it.
        for (service in SERVICES) {
            val row = findViewById<View>(
                resources.getIdentifier("row_${service.key}", "id", packageName)
            )
            val dot = findViewById<ImageView>(
                resources.getIdentifier("dot_${service.key}", "id", packageName)
            )
            val status = findViewById<TextView>(
                resources.getIdentifier("status_${service.key}", "id", packageName)
            )
            if (row != null && dot != null && status != null) {
                rowViews[service.key] = dot to status
                row.setOnClickListener {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(service.url)))
                }
            }
        }

        findViewById<Button>(R.id.btn_refresh_services).setOnClickListener { refreshServices() }
        findViewById<Button>(R.id.btn_open_hub_browser).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(HUB_URL)))
        }
        findViewById<Button>(R.id.btn_open_music_browser).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(MUSIC_URL)))
        }

        showTab(0)
        refreshServices()
    }

    private fun showTab(tab: Int) {
        currentTab = tab
        webHub.visibility = if (tab == 0) View.VISIBLE else View.GONE
        webMusic.visibility = if (tab == 1) View.VISIBLE else View.GONE
        aboutView.visibility = if (tab == 2) View.VISIBLE else View.GONE
        navHub.isSelected = tab == 0
        navMusic.isSelected = tab == 1
        navAbout.isSelected = tab == 2

        if (tab == 0 && !hubLoaded) {
            if (isOnline()) {
                webHub.loadUrl(HUB_URL)
                hubLoaded = true
                offlineView.visibility = View.GONE
            } else {
                offlineView.visibility = View.VISIBLE
            }
        }
        if (tab == 1 && !musicLoaded) {
            if (isOnline()) {
                webMusic.loadUrl(MUSIC_URL)
                musicLoaded = true
                offlineView.visibility = View.GONE
            } else {
                offlineView.visibility = View.VISIBLE
            }
        }
        if (tab == 2) offlineView.visibility = View.GONE
    }

    private fun setupWebView(web: WebView) {
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.useWideViewPort = true
        web.settings.loadWithOverviewMode = true
        web.settings.builtInZoomControls = false
        web.settings.displayZoomControls = false
        web.setBackgroundColor(getColor(R.color.jtgg_navy))
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url.toString()
                return if (isJtggHost(request.url.host)) {
                    false // keep JTGG pages inside the app
                } else {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    true
                }
            }
        }
        web.webChromeClient = WebChromeClient()
    }

    private fun isJtggHost(host: String?): Boolean {
        if (host == null) return false
        return host.endsWith("jtgg-enterprise-4cc26.web.app")
            || host.endsWith("jtgg-hub.duckdns.org")
            || host.endsWith("jtggenterprise.duckdns.org")
            || host.endsWith("jtgg-jellyfin.duckdns.org")
            || host.endsWith("jtgg-files.duckdns.org")
            || host.endsWith("jtgg.art.blog")
    }

    private fun isOnline(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun refreshServices() {
        for ((_, views) in rowViews) {
            views.second.text = "… checking"
            views.second.setTextColor(getColor(R.color.jtgg_grey))
            views.first.setImageResource(R.drawable.dot_unknown)
        }
        lastChecked.text = "Checking now…"
        checkAllServices { results ->
            for ((key, up) in results) {
                val views = rowViews[key] ?: continue
                if (up) {
                    views.first.setImageResource(R.drawable.dot_green)
                    views.second.text = "● UP"
                    views.second.setTextColor(getColor(R.color.status_green))
                } else {
                    views.first.setImageResource(R.drawable.dot_red)
                    views.second.text = "● DOWN"
                    views.second.setTextColor(getColor(R.color.status_red))
                }
            }
            val time = SimpleDateFormat("h:mm a", Locale.US).format(Date())
            lastChecked.text = "Last checked $time"
        }
    }

    override fun onBackPressed() {
        val web = when (currentTab) {
            0 -> webHub
            1 -> webMusic
            else -> null
        }
        if (web != null && web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
