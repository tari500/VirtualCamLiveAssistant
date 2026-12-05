package com.virtualcamlive.assistant

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.SurfaceTexture
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.Surface
import android.view.TextureView
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity(), TextureView.SurfaceTextureListener {
    private var chosen: Uri? = null
    private var player: MediaPlayer? = null
    private var output: Surface? = null
    private var ready = false
    private var prepared = false
    private lateinit var status: TextView
    private lateinit var filename: TextView
    private lateinit var play: Button
    private val bg = Color.rgb(8,13,18)
    private val accent = Color.rgb(66,230,181)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(28), dp(20), dp(20))
            setBackgroundColor(bg)
        }
        root.addView(TextView(this).apply {
            text = "VIRTUALCAM LIVE"
            textSize = 23f
            setTextColor(accent)
            setTypeface(typeface, Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "Video preview 0.2.7"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(8), 0, dp(18))
        })
        val frame = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        val texture = TextureView(this).apply {
            setBackgroundColor(Color.BLACK)
            surfaceTextureListener = this@MainActivity
        }
        frame.addView(texture, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
        root.addView(frame, LinearLayout.LayoutParams(-1, dp(260)))
        filename = label("No video selected")
        root.addView(filename)
        status = label("Choose a video to display its picture above.")
        root.addView(status)
        root.addView(button("CHOOSE VIDEO FROM PHONE") { choose() })
        play = button("PLAY VIDEO") { toggle() }
        root.addView(play)
        root.addView(TextView(this).apply {
            text = "Preview test only. WhatsApp camera replacement is not included."
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(18), 0, 0)
        })
        setContentView(root)
        savedInstanceState?.getString("uri")?.let {
            chosen = Uri.parse(it)
            filename.text = chosen?.lastPathSegment ?: "Selected video"
        }
    }

    private fun label(s: String) = TextView(this).apply {
        text = s; textSize = 13f; setTextColor(Color.WHITE)
        setPadding(0, dp(12), 0, dp(8))
    }

    private fun button(s: String, action: () -> Unit) = Button(this).apply {
        text = s; isAllCaps = false; textSize = 14f; setTextColor(bg)
        background = GradientDrawable().apply { setColor(accent); cornerRadius = dp(14).toFloat() }
        setOnClickListener { action() }
        layoutParams = LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(10) }
    }

    private fun choose() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE); type = "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        try { startActivityForResult(i, 100) }
        catch (_: Exception) { Toast.makeText(this, "Video picker unavailable", Toast.LENGTH_LONG).show() }
    }

    @Deprecated("Platform picker")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            chosen = uri
            filename.text = uri.lastPathSegment ?: "Video selected"
            load()
        }
    }

    private fun load() {
        val uri = chosen ?: return
        if (!ready || output == null) { status.text = "Waiting for video display…"; return }
        release()
        try {
            status.text = "Preparing video…"
            val mp = MediaPlayer()
            player = mp
            mp.setSurface(output)
            mp.setOnPreparedListener {
                prepared = true
                it.start()
                status.text = "Playing video preview"
                play.text = "PAUSE VIDEO"
            }
            mp.setOnCompletionListener {
                status.text = "Video finished"
                play.text = "PLAY VIDEO"
            }
            mp.setOnErrorListener { _, w, e ->
                status.text = "Video decoder error $w/$e"
                play.text = "PLAY VIDEO"
                true
            }
            mp.setDataSource(this, uri)
            mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT)
            mp.prepareAsync()
        } catch (e: Exception) {
            status.text = "Cannot load video: ${e.javaClass.simpleName}"
        }
    }

    private fun toggle() {
        val mp = player
        if (mp == null) {
            if (chosen == null) Toast.makeText(this, "Choose a video first", Toast.LENGTH_SHORT).show()
            else load()
            return
        }
        try {
            if (!prepared) status.text = "Video is loading…"
            else if (mp.isPlaying) { mp.pause(); play.text = "RESUME VIDEO"; status.text = "Paused" }
            else { mp.start(); play.text = "PAUSE VIDEO"; status.text = "Playing video preview" }
        } catch (_: Exception) { load() }
    }

    override fun onSurfaceTextureAvailable(t: SurfaceTexture, w: Int, h: Int) {
        output = Surface(t); ready = true
        if (chosen != null) load()
    }
    override fun onSurfaceTextureSizeChanged(t: SurfaceTexture, w: Int, h: Int) {}
    override fun onSurfaceTextureUpdated(t: SurfaceTexture) {}
    override fun onSurfaceTextureDestroyed(t: SurfaceTexture): Boolean {
        ready = false; release(); output?.release(); output = null
        return true
    }

    private fun release() {
        val old = player; player = null; prepared = false
        try { old?.setOnPreparedListener(null); old?.setOnCompletionListener(null); old?.setOnErrorListener(null) } catch (_: Exception) {}
        try { old?.stop() } catch (_: Exception) {}
        try { old?.reset() } catch (_: Exception) {}
        try { old?.release() } catch (_: Exception) {}
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onSaveInstanceState(out: Bundle) {
        chosen?.let { out.putString("uri", it.toString()) }
        super.onSaveInstanceState(out)
    }
    override fun onPause() {
        try { if (player?.isPlaying == true) player?.pause() } catch (_: Exception) {}
        super.onPause()
    }
    override fun onDestroy() {
        release(); output?.release(); output = null
        super.onDestroy()
    }
}