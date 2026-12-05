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
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity(), TextureView.SurfaceTextureListener {
    private var selectedVideo: Uri? = null
    private var player: MediaPlayer? = null
    private var outputSurface: Surface? = null
    private var surfaceReady = false
    private var pendingPlay = false
    private lateinit var videoName: TextView
    private lateinit var status: TextView
    private lateinit var videoView: TextureView
    private lateinit var playButton: Button
    private var looping = true
    private val bg = Color.rgb(8, 13, 18)
    private val panel = Color.rgb(17, 26, 34)
    private val accent = Color.rgb(66, 230, 181)
    private val white = Color.rgb(245, 248, 250)
    private val muted = Color.rgb(145, 162, 178)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(24))
            setBackgroundColor(bg)
        }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(root) }
        root.addView(text("VIRTUALCAM LIVE", 23f, accent, true))
        root.addView(text("Video preview 0.2.4", 13f, muted, false).apply { setPadding(0, dp(7), 0, dp(20)) })
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(14))
            background = rounded(panel, 20)
        }
        card.addView(text("VIDEO PREVIEW", 13f, white, true))
        val frame = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        videoView = TextureView(this).apply {
            surfaceTextureListener = this@MainActivity
            setOpaque(true)
            setBackgroundColor(Color.BLACK)
        }
        frame.addView(videoView, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER))
        card.addView(frame, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(260)).apply {
            topMargin = dp(12); bottomMargin = dp(12)
        })
        videoName = text("No video selected", 13f, white, true)
        card.addView(videoName)
        status = text("Choose a saved video to preview its picture.", 11f, accent, true).apply { setPadding(0, dp(8), 0, 0) }
        card.addView(status)
        root.addView(card)
        root.addView(makeButton("＋  CHOOSE VIDEO FROM PHONE", true) { chooseVideo() })
        playButton = makeButton("▶  PLAY", false) { togglePlayback() }
        root.addView(playButton)
        root.addView(makeButton("↻  LOOP ON", false) {
            looping = !looping
            player?.isLooping = looping
            (it as Button).text = if (looping) "↻  LOOP ON" else "↻  LOOP OFF"
        })
        root.addView(text("This version tests local video playback. WhatsApp camera-feed output is not included.", 12f, muted, false).apply { setPadding(0, dp(18), 0, 0) })
        setContentView(scroll)
        if (savedInstanceState != null) {
            selectedVideo = savedInstanceState.getString("video_uri")?.let(Uri::parse)
            selectedVideo?.let { videoName.text = it.lastPathSegment ?: "Selected video" }
        }
    }

    private fun chooseVideo() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        try { startActivityForResult(intent, 100) }
        catch (_: Exception) { Toast.makeText(this, "Could not open video picker.", Toast.LENGTH_LONG).show() }
    }

    @Deprecated("Platform picker callback retained for Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: SecurityException) {}
            selectedVideo = uri
            videoName.text = uri.lastPathSegment ?: "Selected video"
            prepareVideo()
        }
    }

    private fun prepareVideo() {
        val uri = selectedVideo ?: return
        releasePlayer()
        if (!surfaceReady || outputSurface == null) {
            pendingPlay = true
            status.text = "VIDEO SELECTED · PREPARING DISPLAY"
            return
        }
        try {
            status.text = "LOADING VIDEO…"
            val mp = MediaPlayer()
            player = mp
            mp.setSurface(outputSurface)
            mp.setOnPreparedListener {
                it.isLooping = looping
                it.start()
                pendingPlay = false
                status.text = "VIDEO READY · PLAYING"
                playButton.text = "Ⅱ  PAUSE"
            }
            mp.setOnCompletionListener {
                status.text = "PLAYBACK FINISHED"
                playButton.text = "▶  PLAY"
            }
            mp.setOnErrorListener { _, what, extra ->
                status.text = "VIDEO ERROR $what/$extra"
                playButton.text = "▶  PLAY"
                Toast.makeText(this, "Could not decode this video. Try a standard MP4.", Toast.LENGTH_LONG).show()
                true
            }
            mp.setDataSource(this, uri)
            mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT)
            mp.prepareAsync()
        } catch (e: Exception) {
            status.text = "VIDEO LOAD FAILED"
            Toast.makeText(this, e.localizedMessage ?: "Video could not be loaded", Toast.LENGTH_LONG).show()
        }
    }

    private fun togglePlayback() {
        val mp = player
        if (mp == null) {
            if (selectedVideo == null) Toast.makeText(this, "Choose a video first.", Toast.LENGTH_SHORT).show()
            else prepareVideo()
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause(); playButton.text = "▶  RESUME"; status.text = "PAUSED"
            } else {
                mp.start(); playButton.text = "Ⅱ  PAUSE"; status.text = "PLAYING PREVIEW"
            }
        } catch (_: IllegalStateException) { prepareVideo() }
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        outputSurface = Surface(surface)
        surfaceReady = true
        if (selectedVideo != null) prepareVideo()
    }
    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}
    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        surfaceReady = false
        outputSurface?.release()
        outputSurface = null
        return true
    }

    private fun releasePlayer() {
        try { player?.stop() } catch (_: Exception) {}
        player?.reset()
        player?.release()
        player = null
    }

    private fun makeButton(caption: String, primary: Boolean, action: (View) -> Unit) = Button(this).apply {
        text = caption; isAllCaps = false; textSize = 14f
        setTextColor(if (primary) bg else white)
        background = rounded(if (primary) accent else panel, 14)
        stateListAnimator = null
        setOnClickListener { action(it) }
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)).apply { topMargin = dp(10) }
    }
    private fun text(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onSaveInstanceState(outState: Bundle) {
        selectedVideo?.let { outState.putString("video_uri", it.toString()) }
        super.onSaveInstanceState(outState)
    }
    override fun onPause() {
        try { if (player?.isPlaying == true) player?.pause() } catch (_: Exception) {}
        super.onPause()
    }
    override fun onDestroy() {
        releasePlayer()
        outputSurface?.release()
        outputSurface = null
        super.onDestroy()
    }
}