package com.ambient.tv.screensaver

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import com.ambient.tv.screensaver.ui.AmbientDisplayView

class PreviewActivity : AppCompatActivity() {

    private lateinit var ambientView: AmbientDisplayView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preview)

        ambientView = findViewById(R.id.ambientDisplayView)
        val profile = when (intent.getStringExtra(EXTRA_PROFILE)) {
            "day" -> false
            "night" -> true
            else -> null
        }
        ambientView.setPreviewProfileOverride(profile)
    }

    companion object { const val EXTRA_PROFILE = "preview_profile" }

    override fun onStart() {
        super.onStart()
        ambientView.startAmbient()
    }

    override fun onStop() {
        ambientView.stopAmbient()
        super.onStop()
    }

    override fun onDestroy() {
        ambientView.destroy()
        super.onDestroy()
    }

    override fun dispatchKeyEvent(event: KeyEvent?): Boolean {
        if (event?.action == KeyEvent.ACTION_UP &&
            (event.keyCode == KeyEvent.KEYCODE_BACK || event.keyCode == KeyEvent.KEYCODE_ESCAPE)
        ) {
            finish()
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        finish()
        return true
    }
}

