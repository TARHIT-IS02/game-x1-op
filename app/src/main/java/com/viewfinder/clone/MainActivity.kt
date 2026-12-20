package com.viewfinder.clone

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.Surface
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.viewfinder.clone.audio.SoundEngine
import com.viewfinder.clone.game.LevelId
import com.viewfinder.clone.gl.GameRenderer
import com.viewfinder.clone.gl.GameSurfaceView
import com.viewfinder.clone.ui.GameHudView

class MainActivity : AppCompatActivity() {

    private lateinit var surfaceView: GameSurfaceView
    private lateinit var renderer: GameRenderer
    private lateinit var hudView: GameHudView
    private lateinit var soundEngine: SoundEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestHighestRefreshRate()

        soundEngine = SoundEngine()
        hudView = GameHudView(this)
        renderer = GameRenderer(soundEngine) { snapshot ->
            hudView.update(snapshot)
        }
        surfaceView = GameSurfaceView(this, renderer)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            surfaceView.holder.addCallback(object : android.view.SurfaceHolder.Callback {
                override fun surfaceCreated(holder: android.view.SurfaceHolder) {
                    holder.surface.setFrameRate(120f, Surface.FRAME_RATE_COMPATIBILITY_FIXED_SOURCE)
                }
                override fun surfaceChanged(holder: android.view.SurfaceHolder, format: Int, width: Int, height: Int) {}
                override fun surfaceDestroyed(holder: android.view.SurfaceHolder) {}
            })
        }

        val root = FrameLayout(this)
        root.addView(surfaceView, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ))
        root.addView(hudView, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ))

        val levelBtn = pillButton("LEVELS", "#CC1E1B24") {
            val names = LevelId.entries.map { "${it.number}. ${it.title}" }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Select Puzzle Level")
                .setItems(names) { _, which ->
                    renderer.pendingLoadLevel = LevelId.entries[which]
                }
                .show()
        }
        val levelParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END
        ).apply { setMargins(0, 26, 28, 0) }
        root.addView(levelBtn, levelParams)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
        }
        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row1.addView(pillButton("REW", "#CC3A4D6B") { renderer.pendingRewind = true }, spaced())
        row1.addView(pillButton("ROT", "#CC5A4366") { renderer.pendingRotatePhoto = 15f }, spaced())
        row1.addView(pillButton("JUMP", "#CC445C4E") { renderer.pendingJump = true }, spaced())

        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row2.addView(pillButton("USE (E)", "#DCE84C2B") { renderer.pendingInteract = true }, spaced())
        row2.addView(pillButton("ALIGN / PLACE", "#DC389854") { renderer.pendingAlignOrPlace = true }, spaced())

        controls.addView(row1)
        controls.addView(row2)
        val ctrlParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.END
        ).apply { setMargins(0, 0, 28, 28) }
        root.addView(controls, ctrlParams)

        setContentView(root)
        enterFullscreen()
    }

    private fun requestHighestRefreshRate() {
        val d = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display else {
            @Suppress("DEPRECATION") windowManager.defaultDisplay
        }
        val bestMode = d?.supportedModes?.maxByOrNull { it.refreshRate }
        if (bestMode != null) {
            val lp = window.attributes
            lp.preferredDisplayModeId = bestMode.modeId
            window.attributes = lp
        }
    }

    private fun pillButton(label: String, bgHex: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            textSize = 13f
            isAllCaps = true
            setPadding(30, 18, 30, 18)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 28f
                setColor(Color.parseColor(bgHex))
                setStroke(2, Color.argb(120, 255, 255, 255))
            }
            setOnClickListener { onClick() }
        }
    }

    private fun spaced(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(10, 8, 0, 0) }

    private fun enterFullscreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            )
        }
    }

    override fun onResume() {
        super.onResume()
        surfaceView.onResume()
    }

    override fun onPause() {
        surfaceView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        soundEngine.release()
        super.onDestroy()
    }
}
