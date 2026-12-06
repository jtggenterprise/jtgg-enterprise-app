package com.jtggenterprise.app

import android.os.Handler
import android.os.Looper
import java.net.HttpURLConnection
import java.net.URL

/** Live JTGG destinations. */
const val HUB_URL = "https://jtgg-enterprise-4cc26.web.app"
const val MUSIC_URL = "https://jtggenterprise.duckdns.org/music.html"

/**
 * The five JTGG services. A service counts as UP if the phone gets ANY
 * HTTP response from it (even a redirect or an error page). Only a
 * network failure or a timeout counts as DOWN.
 */
data class JtggService(val key: String, val name: String, val url: String)

val SERVICES = listOf(
    JtggService("caddy", "Caddy", "https://jtggenterprise.duckdns.org"),
    JtggService("jellyfin", "Jellyfin", "https://jtgg-jellyfin.duckdns.org"),
    JtggService("filebrowser", "FileBrowser", "https://jtgg-files.duckdns.org"),
    JtggService("blog", "JTGG Blog", "https://jtgg.art.blog"),
    JtggService("music", "Music", "https://jtggenterprise.duckdns.org/music.html")
)

fun checkService(url: String, timeoutMs: Int = 5000): Boolean {
    var connection: HttpURLConnection? = null
    return try {
        connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            requestMethod = "GET"
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "JTGG-Enterprise-App/1.0")
        }
        // Any HTTP response at all (200, 302, 404, ...) means the server answered.
        connection.responseCode
        true
    } catch (e: Exception) {
        false
    } finally {
        connection?.disconnect()
    }
}

/** Checks every service on a background thread, then reports on the main thread. */
fun checkAllServices(onResult: (Map<String, Boolean>) -> Unit) {
    Thread {
        val results = SERVICES.associate { it.key to checkService(it.url) }
        Handler(Looper.getMainLooper()).post { onResult(results) }
    }.start()
}
