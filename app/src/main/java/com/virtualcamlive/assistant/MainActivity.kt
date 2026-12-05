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
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private var selectedVideo: Uri? = null
    private lateinit var videoName: TextView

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
            text = "Compatibility test 0.2.2"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(8), 0, dp(24))
        })
        root.addView(TextView(this).apply {
            text = "The app has opened successfully. This simple version checks that the main screen works on your phone before camera and video features are added back."
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, dp(24))
        })

        videoName = TextView(this).apply {
            text = "No video selected"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, dp(18), 0, dp(18))
        }
        root.addView(videoName)

        root.addView(makeButton("CHOOSE VIDEO FROM PHONE") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "video/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                startActivityForResult(intent, 100)
            } catch (e: Exception) {
                Toast.makeText(this, "Video picker unavailable on this phone.", Toast.LENGTH_LONG).show()
            }
        })

        root.addView(makeButton("TEST CAMERA PERMISSION") {
            Toast.makeText(this, "Main screen is stable. Camera testing will be added after this compatibility check.", Toast.LENGTH_LONG).show()
        })
        root.addView(TextView(this).apply {
            text = "WhatsApp camera replacement is not included in this compatibility test."
            textSize = 12f
            setTextColor(Color.rgb(145, 162, 178))
            setPadding(0, dp(28), 0, 0)
        })

        setContentView(root)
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
        params.bottomMargin = dp(12)
        layoutParams = params
    }

    @Deprecated("Uses platform document picker callback for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            selectedVideo = data?.data
            videoName.text = selectedVideo?.lastPathSegment ?: "Video selected"
            Toast.makeText(this, "Video selected. Preview will be restored after compatibility testing.", Toast.LENGTH_LONG).show()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}