package com.virtualcamlive.assistant

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.VideoView
import android.widget.MediaController
import android.widget.Toast

class MainActivity : Activity() {
    private var selectedVideo: Uri? = null
    private lateinit var videoName: TextView
    private lateinit var status: TextView
    private lateinit var videoView: VideoView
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
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }

        root.addView(text("VIRTUALCAM LIVE", 23f, accent, true))
        root.addView(text("Video preview test 0.2.3", 13f, muted, false).apply {
            setPadding(0, dp(7), 0, dp(20))
        })

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(14))
            background = rounded(panel, 20)
        }
        card.addView(text("VIDEO PREVIEW", 13f, white, true))
        videoView = VideoView(this).apply {
            setBackgroundColor(Color.BLACK)
            setOnPreparedListener { mp ->
                mp.isLooping = looping
                status.text = "VIDEO READY · PLAYING"
                playButton.text = "Ⅱ  PAUSE"
                start()
            }
            setOnCompletionListener {
                status.text = "PLAYBACK FINISHED"
                playButton.text = "▶  PLAY"
            }
            setOnErrorListener { _, what, extra ->
                status.text = "VIDEO ERROR ($what / $extra)"
                playButton.text = "▶  PLAY"
                Toast.makeText(this@MainActivity, "This video format could not be played. Try another MP4.", Toast.LENGTH_LONG).show()
                true
            }
        }
        val frame = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            addView(videoView, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ))
        }
        val videoParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(260)
        ).apply { topMargin = dp(12); bottomMargin = dp(12) }
        card.addView(frame, videoParams)

        videoName = text("No video selected", 13f, white, true)
        card.addView(videoName)
        status = text("Choose a saved video to see its picture here.", 11f, accent, true).apply {
            setPadding(0, dp(8), 0, 0)
        }
        card.addView(status)
        root.addView(card)

        root.addView(makeButton("＋  CHOOSE VIDEO FROM PHONE", true) { chooseVideo() })
        playButton = makeButton("▶  PLAY", false) { togglePlayback() }
        root.addView(playButton)
        root.addView(makeButton("↻  LOOP ON", false) {
            looping = !looping
            (it as Button).text = if (looping) "↻  LOOP ON" else "↻  LOOP OFF"
            Toast.makeText(this, if (looping) "Loop enabled" else "Loop disabled", Toast.LENGTH_SHORT).show()
        })
        root.addView(text(
            "This version tests local video playback only. It does not send video into WhatsApp calls.",
            12f, muted, false
        ).apply { setPadding(0, dp(18), 0, 0) })

        setContentView(scroll)
    }

    private fun chooseVideo() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        try {
            startActivityForResult(intent, 100)
        } catch (_: Exception) {
            Toast.makeText(this, "Could not open the phone's video picker.", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Platform document picker callback retained for Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            selectedVideo = uri
            videoName.text = uri.lastPathSegment?.substringAfterLast('/') ?: "Selected video"
            status.text = "LOADING VIDEO…"
            try {
                videoView.stopPlayback()
                videoView.setVideoURI(uri)
                videoView.requestFocus()
            } catch (e: Exception) {
                status.text = "Could not open selected video."
                Toast.makeText(this, e.localizedMessage ?: "Video error", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun togglePlayback() {
        if (selectedVideo == null) {
            Toast.makeText(this, "Choose a video first.", Toast.LENGTH_SHORT).show()
            return
        }
        if (videoView.isPlaying) {
            videoView.pause()
            playButton.text = "▶  RESUME"
            status.text = "PAUSED"
        } else {
            videoView.start()
            playButton.text = "Ⅱ  PAUSE"
            status.text = "PLAYING PREVIEW"
        }
    }

    private fun makeButton(caption: String, primary: Boolean, action: (View) -> Unit) =
        Button(this).apply {
            text = caption
            isAllCaps = false
            textSize = 14f
            setTextColor(if (primary) bg else white)
            background = rounded(if (primary) accent else panel, 14)
            stateListAnimator = null
            setOnClickListener { view -> action(view) }
            val p = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54)
            ).apply { topMargin = dp(10) }
            layoutParams = p
        }

    private fun text(value: String, size: Float, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onPause() {
        if (::videoView.isInitialized && videoView.isPlaying) videoView.pause()
        super.onPause()
    }

    override fun onDestroy() {
        if (::videoView.isInitialized) videoView.stopPlayback()
        super.onDestroy()
    }
}