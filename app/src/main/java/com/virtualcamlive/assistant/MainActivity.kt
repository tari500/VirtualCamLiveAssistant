package com.virtualcamlive.assistant

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import java.io.File

class MainActivity : ComponentActivity() {
    private lateinit var cameraPreview: PreviewView
    private lateinit var videoView: TextureView
    private var videoPlayer: ExoPlayer? = null
    private lateinit var selectedName: TextView
    private lateinit var statusText: TextView
    private lateinit var playButton: Button
    private lateinit var cameraButton: Button
    private var selectedUri: Uri? = null
    private var looping = true
    private var useFrontCamera = true

    companion object {
        private const val PICK_VIDEO = 4102
        private const val CAMERA_REQUEST = 4103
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
        ensureCameraPermission()
        window.decorView.post { showPreviousCrashReport() }
    }

    private fun showPreviousCrashReport() {
        val reportFile = File(filesDir, "last_crash.txt")
        if (!reportFile.exists()) return
        val report = try { reportFile.readText() } catch (_: Exception) { "Crash report could not be read." }
        AlertDialog.Builder(this)
            .setTitle("Previous startup crash captured")
            .setMessage(report.take(5000))
            .setPositiveButton("Close", null)
            .setNeutralButton("Clear report") { _, _ -> reportFile.delete() }
            .show()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(BG)
            setPadding(dp(16), dp(14), dp(16), dp(20))
        }
        val scroll = android.widget.ScrollView(this).apply {
            isFillViewport = true
            addView(root)
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(TextView(this).apply {
            text = "◉"
            textSize = 27f
            setTextColor(ACCENT)
            gravity = Gravity.CENTER
            background = rounded(PANEL_ALT, 15)
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        })
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(11), 0, 0, 0)
        }
        brand.addView(label("VIRTUALCAM", 12f, ACCENT, true))
        brand.addView(label("LIVE ASSISTANT", 10f, MUTED, true))
        top.addView(brand)
        top.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        top.addView(label("DIAGNOSTIC  0.2.1", 10f, MUTED, true).apply {
            background = rounded(PANEL, 30)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        })
        root.addView(top)

        root.addView(label("Your camera,", 28f, WHITE, true).apply { setPadding(0, dp(22), 0, 0) })
        root.addView(label("your style.", 28f, ACCENT, true))
        root.addView(label("Test your real camera or preview a saved video clip.", 13f, MUTED, false).apply {
            setPadding(0, dp(6), 0, dp(16))
        })

        val cameraCard = panel()
        cameraCard.addView(sectionHeader("CAMERA TEST", "READY"))
        cameraPreview = PreviewView(this).apply {
            setBackgroundColor(Color.BLACK)
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
        cameraCard.addView(cameraPreview, matchParams(dp(210), dp(12)))
        cameraButton = actionButton("START CAMERA", false) { ensureCameraPermission() }
        cameraCard.addView(cameraButton, matchParams(dp(48), dp(10)))
        root.addView(cameraCard, matchParams(null, dp(12)))

        val videoCard = panel()
        videoCard.addView(sectionHeader("VIDEO PREVIEW", "LOCAL FILE"))
        videoView = TextureView(this).apply { setBackgroundColor(Color.BLACK) }
        videoCard.addView(videoView, matchParams(dp(220), dp(12)))
        selectedName = label("No video selected", 13f, WHITE, true).apply {
            setPadding(dp(2), dp(10), dp(2), dp(2))
            maxLines = 2
        }
        videoCard.addView(selectedName)
        statusText = label("Choose a video to preview it here.", 10f, ACCENT, true).apply {
            setPadding(dp(2), dp(6), dp(2), 0)
        }
        videoCard.addView(statusText)

        root.addView(videoCard, matchParams(null, dp(12)))
        root.addView(actionButton("＋   Choose video from phone", true) { chooseVideo() }, matchParams(dp(54), dp(12)))
        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        playButton = actionButton("▶  PLAY", false) { playVideo() }
        controls.addView(playButton, weightParams())
        controls.addView(actionButton("■  STOP", false) {
            videoPlayer?.stop()
            statusText.text = "STOPPED"
            playButton.text = "▶  PLAY"
        }, weightParams())
        root.addView(controls, matchParams(dp(48), dp(8)))
        root.addView(actionButton("↻  LOOP ON", false) {
            looping = !looping
            videoPlayer?.repeatMode = if (looping) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            (it as Button).text = if (looping) "↻  LOOP ON" else "↻  LOOP OFF"
        }, matchParams(dp(46), dp(8)))

        val note = panel()
        note.setBackgroundColor(0xFF17231F.toInt())
        note.addView(label("WHATSAPP STATUS", 11f, ACCENT, true))
        note.addView(label(
            "Camera test and video preview work inside this app. Sending either feed into a WhatsApp call is not enabled yet.",
            12f, WHITE, false
        ).apply { setPadding(0, dp(7), 0, 0) })
        root.addView(note, matchParams(null, dp(12)))
        root.addView(label("Diagnostic build: startup errors are recorded for troubleshooting.", 10f, MUTED, false).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(6))
        })
        setContentView(scroll)
    }

    private fun panel() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(PANEL, 20)
        setPadding(dp(12), dp(12), dp(12), dp(13))
    }

    private fun sectionHeader(title: String, tag: String) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        addView(label(title, 11f, WHITE, true))
        addView(View(this@MainActivity), LinearLayout.LayoutParams(0, 1, 1f))
        addView(label(tag, 9f, ACCENT, true).apply {
            background = rounded(0xFF17382F.toInt(), 25)
            setPadding(dp(9), dp(6), dp(9), dp(6))
        })
    }

    private fun ensureCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            requestPermissions(arrayOf(Manifest.permission.CAMERA), CAMERA_REQUEST)
        }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                val provider = future.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(cameraPreview.surfaceProvider) }
                val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                provider.unbindAll()
                provider.bindToLifecycle(this, selector, preview)
                cameraButton.text = "↻  SWITCH CAMERA"
                cameraButton.setOnClickListener { useFrontCamera = !useFrontCamera; startCamera() }
            } catch (e: Exception) {
                Toast.makeText(this, "Camera unavailable: ${e.localizedMessage ?: "unknown error"}", Toast.LENGTH_LONG).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) startCamera()
            else Toast.makeText(this, "Camera permission is needed for the camera test.", Toast.LENGTH_LONG).show()
        }
    }

    private fun ensurePlayer() {
        if (videoPlayer != null) return
        videoPlayer = ExoPlayer.Builder(this).build().also { player ->
            player.setVideoTextureView(videoView)
            player.repeatMode = if (looping) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            player.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    when (playbackState) {
                        Player.STATE_READY -> {
                            statusText.text = if (player.isPlaying) "VIDEO READY  ·  PLAYING PREVIEW" else "VIDEO READY"
                            playButton.text = if (player.isPlaying) "Ⅱ  PAUSE" else "▶  PLAY"
                        }
                        Player.STATE_ENDED -> {
                            statusText.text = "PLAYBACK FINISHED"
                            playButton.text = "▶  PLAY AGAIN"
                        }
                        Player.STATE_BUFFERING -> statusText.text = "LOADING VIDEO…"
                    }
                }
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    statusText.text = "VIDEO COULD NOT BE DISPLAYED"
                    Toast.makeText(this@MainActivity, "Unable to display this video. Try another MP4 file.", Toast.LENGTH_LONG).show()
                }
            })
        }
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
        if (requestCode == PICK_VIDEO && resultCode == Activity.RESULT_OK) {
            val uri = data?.data ?: return
            try { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: SecurityException) { }
            selectedUri = uri
            selectedName.text = uri.lastPathSegment?.substringAfterLast('/') ?: "Selected video"
            ensurePlayer()
            videoPlayer?.apply {
                stop()
                clearMediaItems()
                setMediaItem(MediaItem.fromUri(uri))
                prepare()
                playWhenReady = true
            }
            statusText.text = "LOADING VIDEO…"
            playButton.text = "LOADING…"
        }
    }

    private fun playVideo() {
        if (selectedUri == null) {
            Toast.makeText(this, "Choose a video first.", Toast.LENGTH_SHORT).show()
            return
        }
        ensurePlayer()
        val player = videoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            statusText.text = "PAUSED"
            playButton.text = "▶  RESUME"
        } else {
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
            player.play()
            statusText.text = "PLAYING VIDEO PREVIEW"
            playButton.text = "Ⅱ  PAUSE"
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun actionButton(value: String, primary: Boolean, onClick: (View) -> Unit) = Button(this).apply {
        text = value
        textSize = 13f
        isAllCaps = false
        setTextColor(if (primary) BG else WHITE)
        background = rounded(if (primary) ACCENT else PANEL_ALT, 15)
        minHeight = dp(44)
        stateListAnimator = null
        setOnClickListener(onClick)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun matchParams(height: Int?, top: Int = 0) = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, height ?: ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = dp(top) }

    private fun weightParams() = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
        marginStart = dp(4); marginEnd = dp(4)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        videoPlayer?.clearVideoTextureView(videoView)
        videoPlayer?.release()
        videoPlayer = null
        super.onDestroy()
    }
}