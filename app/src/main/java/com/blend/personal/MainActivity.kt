package com.blend.personal

import android.app.Activity
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private val players = arrayOfNulls<MediaPlayer>(2)
    private val titles = arrayOfNulls<TextView>(2)
    private var pendingDeck = 0
    private var crossfade = 0.0
    private var fading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 24)
            setBackgroundColor(0xff10131c.toInt())
        }
        fun label(s: String, size: Float = 18f): TextView = TextView(this).apply {
            text = s
            textSize = size
            setTextColor(0xfff4f4f6.toInt())
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(0, 16, 0, 16)
        }
        fun button(s: String, action: () -> Unit): Button = Button(this).apply {
            text = s
            setOnClickListener { action() }
        }
        root.addView(label("BLEND", 36f))
        root.addView(label("PERSONAL DJ LAB • v0.1", 14f))
        for (deck in 0..1) {
            root.addView(label("DECK ${if (deck == 0) "A" else "B"}", 23f))
            titles[deck] = label("No track loaded", 14f).also { root.addView(it) }
            root.addView(button("Load audio file") {
                pendingDeck = deck
                startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    type = "audio/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                }, 100)
            })
            root.addView(button("Play / Pause") {
                val p = players[deck] ?: return@button
                if (p.isPlaying) p.pause() else p.start()
            })
        }
        root.addView(label("CROSSFADER", 17f))
        root.addView(SeekBar(this).apply {
            max = 1000
            progress = 0
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        fading = false
                        crossfade = progress / 1000.0
                        applyVolumes()
                    }
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }.also { fader = it })
        root.addView(button("Auto-mix A → B (8 seconds)") { autoMix() })
        root.addView(button("Open YouTube Music") {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com/")))
        })
        root.addView(label("YouTube Music catalog audio is not available to these decks. Use audio files you own for mixing tests.", 13f))
        setContentView(root)
    }

    private var fader: SeekBar? = null
    private fun applyVolumes() {
        val a = cos(crossfade * Math.PI / 2).toFloat()
        val b = sin(crossfade * Math.PI / 2).toFloat()
        players[0]?.setVolume(a, a)
        players[1]?.setVolume(b, b)
    }
    private fun autoMix() {
        if (players.any { it == null }) return
        fading = true
        crossfade = 0.0
        fader?.progress = 0
        players[0]?.start()
        players[1]?.start()
        val started = android.os.SystemClock.uptimeMillis()
        fun step() {
            if (!fading) return
            val elapsed = android.os.SystemClock.uptimeMillis() - started
            crossfade = (elapsed / 8000.0).coerceIn(0.0, 1.0)
            fader?.progress = (crossfade * 1000).toInt()
            applyVolumes()
            if (crossfade < 1.0) handler.postDelayed({ step() }, 40)
            else { players[0]?.pause(); fading = false }
        }
        step()
    }
    @Deprecated("Legacy activity result for simple prototype")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 100 || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        val deck = pendingDeck
        try {
            val p = MediaPlayer().apply { setDataSource(this@MainActivity, uri); prepare() }
            players[deck]?.release()
            players[deck] = p
            titles[deck]?.text = uri.lastPathSegment?.substringAfterLast('/') ?: "Audio loaded"
            applyVolumes()
        } catch (e: Exception) {
            titles[deck]?.text = "Cannot load this audio: ${e.message}"
        }
    }
    override fun onDestroy() {
        fading = false
        handler.removeCallbacksAndMessages(null)
        players.forEach { it?.release() }
        super.onDestroy()
    }
}
