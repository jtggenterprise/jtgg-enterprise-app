package com.jtggenterprise.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View

/**
 * Splash screen: the JTGG lockup on navy, with the stage frame that
 * opens every JTGG page. Advances to the main screen after a beat,
 * or immediately on tap.
 */
class SplashActivity : Activity() {

    private var started = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        findViewById<View>(android.R.id.content).setOnClickListener { go() }
        Handler(Looper.getMainLooper()).postDelayed({ go() }, 1400)
    }

    private fun go() {
        if (started) return
        started = true
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
