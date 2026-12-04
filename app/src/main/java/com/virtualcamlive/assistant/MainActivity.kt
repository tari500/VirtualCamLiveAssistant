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
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.VideoView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var videoView: VideoView
    private lateinit var selectedName: TextView
    private lateinit var statusText: TextView
    private lateinit var playButton: Button
    private lateinit var loopButton: Button

    private var selectedUri: Uri? = null
    private var looping = true
    private var isPrepared = false

    companion object {
        private const val PICK_VIDEO = 4102
        private const val BG = 0xFF080D12.toInt()
        private const val PANEL = 0xFF111A22.toInt()
        private const val PANEL_ALT = 0xFF18242E.toInt()
        private const val ACCENT = 0xFF42E6B5.toInt()
        private const val MUTED = 0xFF91A2B2.toInt()
        private const val WHITE = 0xFFF5F8FA.toInt()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = BG
        window.navigationBarColor = BG
        buildInterface()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(BG)
            setPadding(dp(18), dp(14), dp(18), dp(18))
        }

        val scroll = android.widget.ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val brandIcon = TextView(this).apply {
            text = "◉"
            textSize = 27f
            setTextColor(ACCENT)
            gravity = Gravity.CENTER
            background = rounded(PANEL_ALT, 15)
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        }
        top.addView(brandIcon)

        val brandText = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), 0, 0, 0)
        }
        brandText.addView(label("VIRTUALCAM", 12f, ACCENT, true))
        brandText.addView(label("LIVE ASSISTANT", 10f, MUTED, true))
        top.addView(brandText)
        val version = label("BETA  0.1", 10f, MUTED, true).apply {
            gravity = Gravity.CENTER
            background = rounded(PANEL, 30)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        top.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        top.addView(version)
        root.addView(top)

        root.addView(label("Your camera,", 29f, WHITE, true).apply {
            setPadding(0, dp(25), 0, 0)
        })
        root.addView(label("your style.", 29f, ACCENT, true))
        root.addView(label("Prepare a video clip for your live camera session.", 13f, MUTED, false).apply {
            setPadding(0, dp(7), 0, dp(18))
        })

        val previewCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(PANEL, 22)
            setPadding(dp(12), dp(12), dp(12), dp(13))
        }

        val previewHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        previewHeader.addView(label("LIVE PREVIEW", 11f, WHITE, true))
        previewHeader.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        val previewStatus = label("●  LOCAL", 10f, ACCENT, true).apply {
            background = rounded(0xFF17382F.toInt(), 30)
            setPadding(dp(10), dp(6), dp(10), dp(6))
        }
        previewHeader.addView(previewStatus)
        previewCard.addView(previewHeader)

        videoView = VideoView(this).apply {
            setBackgroundColor(Color.BLACK)
            setOnPreparedListener { player ->
                isPrepared = true
                player.isLooping = looping
                statusText.text = "VIDEO READY  ·  Preview on this phone"
                playButton.text = "▶  PLAY"
            }
            setOnCompletionListener {
                statusText.text = "PLAYBACK FINISHED"
                playButton.text = "▶  PLAY AGAIN"
            }
            setOnErrorListener { _, what, extra ->
                isPrepared = false
                statusText.text = "UNABLE TO PLAY THIS VIDEO"
                Toast.makeText(this@MainActivity, "This video format could not be played.", Toast.LENGTH_LONG).show()
                true
            }
        }
        previewCard.addView(videoView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(205)
        ).apply {
            topMargin = dp(12)
        })

        selectedName = label("No video selected yet", 14f, WHITE, true).apply {
            setPadding(dp(2), dp(13), dp(2), dp(2))
            maxLines = 2
        }
        previewCard.addView(selectedName)

        statusText = label("READY  ·  CHOOSE A VIDEO TO BEGIN", 10f, ACCENT, true).apply {
            setPadding(dp(2), dp(7), dp(2), 0)
        }
        previewCard.addView(statusText)
        root.addView(previewCard)

        val choose = actionButton("＋   Choose a video", true) { chooseVideo() }
        root.addView(choose, matchParams(dp(54), dp(16)))

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        playButton = actionButton("▶  PLAY", false) { playVideo() }
        val pause = actionButton("Ⅱ  PAUSE", false) {
            if (videoView.isPlaying) {
                videoView.pause()
                statusText.text = "PAUSED"
                playButton.text = "▶  RESUME"
            }
        }
        controls.addView(playButton, weightParams())
        controls.addView(pause, weightParams())
        root.addView(controls, matchParams(dp(49), dp(9)))

        loopButton = actionButton("↻  LOOP ON", false) {
            looping = !looping
            loopButton.text = if (looping) "↻  LOOP ON" else "↻  LOOP OFF"
            statusText.text = if (selectedUri == null) "READY  ·  CHOOSE A VIDEO TO BEGIN" else "LOOP SETTING UPDATED"
        }
        root.addView(loopButton, matchParams(dp(48), dp(9)))

        val integrationCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(0xFF17231F.toInt(), 17)
            setPadding(dp(14), dp(13), dp(14), dp(13))
        }
        integrationCard.addView(label("WHATSAPP INTEGRATION", 11f, ACCENT, true))
        integrationCard.addView(label(
            "This version plays your selected clip in the app preview. Direct camera replacement inside WhatsApp is a separate system-level feature and is not active yet.",
            12f, WHITE, false
        ).apply { setPadding(0, dp(7), 0, 0) })
        root.addView(integrationCard, matchParams(null, dp(14)))

        root.addView(label("Made for Android  •  Keep the app open during preview", 10f, MUTED, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(8))
        })

        setContentView(scroll)
    }

    private fun chooseVideo() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, PICK_VIDEO)
    }

    @Deprecated("Uses document picker callback for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_VIDEO && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Some providers grant temporary read access only.
            }
            selectedUri = uri
            selectedName.text = uri.lastPathSegment?.substringAfterLast('/') ?: "Selected video"
            videoView.stopPlayback()
            videoView.setVideoURI(uri)
            isPrepared = false
            playButton.text = "▶  PLAY"
            statusText.text = "VIDEO SELECTED  ·  PRESS PLAY"
        }
    }

    private fun playVideo() {
        if (selectedUri == null) {
            Toast.makeText(this, "Choose a video first.", Toast.LENGTH_SHORT).show()
            return
        }
        videoView.start()
        statusText.text = "PLAYING  ·  LOCAL PREVIEW"
        playButton.text = "▶  PLAYING"
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun label(textValue: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = textValue
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun actionButton(textValue: String, primary: Boolean, onClick: () -> Unit): Button =
        Button(this).apply {
            text = textValue
            textSize = 13f
            isAllCaps = false
            setTextColor(if (primary) BG else WHITE)
            background = rounded(if (primary) ACCENT else PANEL_ALT, 15)
            minHeight = dp(45)
            stateListAnimator = null
            setOnClickListener { onClick() }
        }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun matchParams(height: Int?, top: Int = 0) =
        LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            height ?: ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(top) }

    private fun weightParams() =
        LinearLayout.LayoutParams(0, dp(49), 1f).apply {
            marginStart = dp(4)
            marginEnd = dp(4)
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (::videoView.isInitialized) videoView.stopPlayback()
        super.onDestroy()
    }
}
