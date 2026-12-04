package com.virtualcamlive.assistant

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.media.MediaPlayer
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
    private lateinit var status: TextView
    private lateinit var loopButton: Button
    private var selectedUri: Uri? = null
    private var looping = true
    private var prepared = false
    private var mediaPlayer: MediaPlayer? = null

    private val pickerRequest = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(9, 13, 18)
        window.navigationBarColor = Color.rgb(9, 13, 18)
        buildScreen()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
            setBackgroundColor(Color.rgb(9, 13, 18))
        }

        val brand = TextView(this).apply {
            text = "VIRTUALCAM"
            textSize = 13f
            letterSpacing = 0.18f
            setTextColor(Color.rgb(39, 215, 161))
        }
        page.addView(brand)

        val heading = TextView(this).apply {
            text = "Live Assistant"
            textSize = 27f
            setTextColor(Color.WHITE)
            setPadding(0, dp(5), 0, dp(3))
        }
        page.addView(heading)

        val subtitle = TextView(this).apply {
            text = "Choose a video and control its playback"
            textSize = 14f
            setTextColor(Color.rgb(164, 176, 190))
        }
        page.addView(subtitle)

        videoView = VideoView(this).apply {
            setBackgroundColor(Color.BLACK)
            setOnPreparedListener { mp ->
                prepared = true
                mediaPlayer = mp
                mp.isLooping = looping
                status.text = "VIDEO READY · Preview only"
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            setOnCompletionListener {
                status.text = if (looping) "Playing loop" else "Playback finished"
            }
            setOnErrorListener { _, what, extra ->
                prepared = false
                status.text = "Could not play this video ($what/$extra)"
                Toast.makeText(this@MainActivity, "This video format may not be supported.", Toast.LENGTH_LONG).show()
                true
            }
        }
        val videoParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ).apply {
            topMargin = dp(20)
            bottomMargin = dp(14)
        }
        page.addView(videoView, videoParams)

        selectedName = TextView(this).apply {
            text = "No video selected"
            textSize = 15f
            setTextColor(Color.WHITE)
            maxLines = 2
        }
        page.addView(selectedName)

        status = TextView(this).apply {
            text = "READY · Choose a video to begin"
            textSize = 11f
            letterSpacing = 0.06f
            setTextColor(Color.rgb(39, 215, 161))
            setPadding(0, dp(7), 0, dp(13))
        }
        page.addView(status)

        val choose = makeButton("CHOOSE VIDEO", true) { openPicker() }
        page.addView(choose, buttonParams())

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        val play = makeButton("PLAY", false) { playVideo() }
        val pause = makeButton("PAUSE", false) {
            if (videoView.isPlaying) {
                videoView.pause()
                status.text = "PAUSED"
            }
        }
        val stop = makeButton("STOP", false) {
            if (selectedUri != null) {
                videoView.stopPlayback()
                prepared = false
                mediaPlayer = null
                videoView.setVideoURI(selectedUri)
                status.text = "STOPPED"
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
        controls.addView(play, weightedButtonParams())
        controls.addView(pause, weightedButtonParams())
        controls.addView(stop, weightedButtonParams())
        page.addView(controls)

        loopButton = makeButton("LOOP: ON", false) {
            looping = !looping
            mediaPlayer?.isLooping = looping
            loopButton.text = if (looping) "LOOP: ON" else "LOOP: OFF"
            status.text = if (prepared) "SETTING UPDATED" else "READY"
        }
        page.addView(loopButton, buttonParams())

        val note = TextView(this).apply {
            text = "Important: this build previews videos inside this app. It does not yet replace the WhatsApp camera feed."
            textSize = 12f
            setTextColor(Color.rgb(164, 176, 190))
            setPadding(0, dp(14), 0, 0)
        }
        page.addView(note)

        setContentView(page)
    }

    private fun openPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, pickerRequest)
    }

    @Deprecated("Use Activity Result APIs in a future iteration")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == pickerRequest && resultCode == Activity.RESULT_OK) {
            val uri = data?.data ?: return
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
                // Some document providers grant only temporary access.
            }
            selectedUri = uri
            selectedName.text = uri.lastPathSegment?.substringAfterLast('/') ?: "Selected video"
            videoView.stopPlayback()
            mediaPlayer = null
            videoView.setVideoURI(uri)
            prepared = false
            status.text = "VIDEO SELECTED · Press PLAY"
        }
    }

    private fun playVideo() {
        val uri = selectedUri
        if (uri == null) {
            Toast.makeText(this, "Choose a video first.", Toast.LENGTH_SHORT).show()
            return
        }
        if (videoView.isPlaying) {
            status.text = "ALREADY PLAYING"
        } else {
            videoView.start()
            status.text = "PLAYING · Preview only"
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun makeButton(label: String, primary: Boolean, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 13f
            setTextColor(if (primary) Color.rgb(7, 20, 17) else Color.WHITE)
            setBackgroundColor(if (primary) Color.rgb(39, 215, 161) else Color.rgb(31, 42, 54))
            setOnClickListener { action() }
            minHeight = dp(48)
        }
    }

    private fun buttonParams() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, dp(50)
    ).apply { topMargin = dp(8) }

    private fun weightedButtonParams() = LinearLayout.LayoutParams(
        0, dp(48), 1f
    ).apply { marginEnd = dp(5); marginStart = dp(5) }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        videoView.stopPlayback()
        mediaPlayer = null
        super.onDestroy()
    }
}
