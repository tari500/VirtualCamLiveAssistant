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
import android.widget.Button
import android.widget.LinearLayout
import android.widget.MediaController
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView

class MainActivity : Activity() {
    private var selectedVideo: Uri? = null
    private lateinit var videoName: TextView
    private lateinit var playbackStatus: TextView
    private lateinit var videoView: VideoView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 13, 18)
        window.navigationBarColor = Color.rgb(8, 13, 18)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(dp(22), dp(28), dp(22), dp(24))
            setBackgroundColor(Color.rgb(8, 13, 18))
        }

        root.addView(TextView(this).apply {
            text = "VIRTUALCAM LIVE"
            textSize = 23f
            setTextColor(Color.rgb(66, 230, 181))
            setTypeface(typeface, Typeface.BOLD)
        })
        root.addView(TextView(this).apply {
            text = "Video preview test 0.2.6"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(8), 0, dp(16))
        })

        videoName = TextView(this).apply {
            text = "No video selected"
            textSize = 13f
            setTextColor(Color.WHITE)
            setPadding(0, dp(6), 0, dp(10))
        }
        root.addView(videoName)

        videoView = VideoView(this).apply {
            setBackgroundColor(Color.BLACK)
            visibility = View.GONE
        }
        root.addView(videoView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(220)
        ))

        playbackStatus = TextView(this).apply {
            text = "Choose a video to preview it here."
            textSize = 13f
            setTextColor(Color.rgb(180, 195, 205))
            setPadding(0, dp(10), 0, dp(14))
        }
        root.addView(playbackStatus)

        root.addView(makeButton("CHOOSE VIDEO FROM PHONE") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "video/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            try {
                startActivityForResult(intent, 100)
            } catch (e: Exception) {
                Toast.makeText(this, "Video picker unavailable on this phone.", Toast.LENGTH_LONG).show()
            }
        })

        root.addView(makeButton("PLAY VIDEO AGAIN") {
            if (selectedVideo != null) {
                videoView.start()
                playbackStatus.text = "Playing preview"
            } else {
                Toast.makeText(this, "Choose a video first.", Toast.LENGTH_SHORT).show()
            }
        })

        root.addView(TextView(this).apply {
            text = "This is an on-screen preview test. WhatsApp camera replacement is not included."
            textSize = 12f
            setTextColor(Color.rgb(145, 162, 178))
            setPadding(0, dp(18), 0, 0)
        })

        setContentView(root)
    }

    private fun loadPreview(uri: Uri) {
        selectedVideo = uri
        videoName.text = uri.lastPathSegment ?: "Video selected"
        videoView.visibility = View.VISIBLE
        playbackStatus.text = "Loading video…"
        val controller = MediaController(this)
        controller.setAnchorView(videoView)
        videoView.setMediaController(controller)
        videoView.setOnPreparedListener { player ->
            player.isLooping = false
            playbackStatus.text = "Video ready"
            videoView.start()
        }
        videoView.setOnCompletionListener {
            playbackStatus.text = "Video finished. Tap PLAY VIDEO AGAIN to replay."
        }
        videoView.setOnErrorListener { _, what, extra ->
            playbackStatus.text = "Could not play this video. Please try another MP4 video."
            Toast.makeText(this, "Video playback error ($what/$extra).", Toast.LENGTH_LONG).show()
            true
        }
        try {
            videoView.setVideoURI(uri)
            videoView.requestFocus()
        } catch (e: Exception) {
            playbackStatus.text = "Could not open this video."
            Toast.makeText(this, "Unable to open selected video.", Toast.LENGTH_LONG).show()
        }
    }

    private fun makeButton(caption: String, action: () -> Unit) = Button(this).apply {
        text = caption
        isAllCaps = false
        textSize = 14f
        setTextColor(Color.rgb(8, 13, 18))
        background = GradientDrawable().apply {
            setColor(Color.rgb(66, 230, 181))
            cornerRadius = dp(14).toFloat()
        }
        setPadding(dp(12), dp(12), dp(12), dp(12))
        setOnClickListener { action() }
        val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(54))
        params.bottomMargin = dp(10)
        layoutParams = params
    }

    @Deprecated("Uses platform document picker callback for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri = data?.data
            if (uri != null) {
                try {
                    val flags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                    contentResolver.takePersistableUriPermission(uri, flags and Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {
                    // Some document providers grant temporary read access only.
                }
                loadPreview(uri)
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}