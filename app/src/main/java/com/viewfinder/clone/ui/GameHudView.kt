package com.viewfinder.clone.ui

import android.content.Context
import android.graphics.*
import android.view.View
import com.viewfinder.clone.game.HudSnapshot

class GameHudView(context: Context) : View(context) {
    private var hud = HudSnapshot()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private var rainPhase = 0f

    fun update(snapshot: HudSnapshot) {
        hud = snapshot
        rainPhase = (rainPhase + 38f) % 1000f
        postInvalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w * 0.5f
        val cy = h * 0.5f

        // Subtle animated rain streaks for Level 1 (matches 0:06-0:09 in video)
        if (hud.rainEnabled) {
            paint.color = Color.argb(65, 225, 238, 255)
            paint.strokeWidth = 2.2f
            for (i in 0 until 42) {
                val rx = ((i * 97 + rainPhase * 0.4f) % w)
                val ry = ((i * 151 + rainPhase * 2.1f) % h)
                canvas.drawLine(rx, ry, rx - 8f, ry + 34f, paint)
            }
        }


        // Persistent Virtual Joystick Controller (Bottom-Left)
        val jx = 160f
        val jy = h - 165f
        val jr = 96f
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(if (hud.joyActive) 115 else 75, 22, 18, 28)
        canvas.drawCircle(jx, jy, jr, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        paint.color = Color.argb(150, 255, 255, 255)
        canvas.drawCircle(jx, jy, jr, paint)

        // Inner draggable thumb knob
        val kx = jx + hud.joyX * (jr * 0.58f)
        val ky = jy - hud.joyY * (jr * 0.58f)
        paint.style = Paint.Style.FILL
        paint.color = if (hud.joyActive) Color.argb(230, 232, 76, 43) else Color.argb(190, 245, 240, 245)
        canvas.drawCircle(kx, ky, 38f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.WHITE
        canvas.drawCircle(kx, ky, 38f, paint)
        paint.style = Paint.Style.FILL
        paint.textSize = 18f
        paint.color = Color.argb(200, 255, 255, 255)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("MOVE", jx, jy + jr + 28f, paint)
        paint.textAlign = Paint.Align.LEFT

        // Center crosshair dot + alignment ring

        paint.style = Paint.Style.FILL
        paint.color = if (hud.canAlign) Color.rgb(168, 240, 120) else Color.argb(225, 255, 255, 255)
        canvas.drawCircle(cx, cy, if (hud.canAlign) 8f else 5f, paint)

        if (hud.alignProgress > 0.22f) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 6f
            paint.color = Color.argb(80, 255, 255, 255)
            rect.set(cx - 40f, cy - 40f, cx + 40f, cy + 40f)
            canvas.drawArc(rect, 0f, 360f, false, paint)
            paint.color = if (hud.canAlign) Color.rgb(168, 240, 120) else Color.rgb(255, 198, 120)
            canvas.drawArc(rect, -90f, hud.alignProgress * 360f, false, paint)
        }

        // Top-left level badge & objective
        paint.style = Paint.Style.FILL
        paint.color = Color.argb(165, 22, 18, 28)
        rect.set(28f, 24f, minOf(w * 0.62f, 690f), 118f)
        canvas.drawRoundRect(rect, 18f, 18f, paint)

        paint.color = Color.WHITE
        paint.textSize = 29f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText("LEVEL ${hud.levelNumber}/6 · ${hud.levelTitle}", 48f, 62f, paint)

        paint.color = Color.rgb(235, 215, 222)
        paint.textSize = 21f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText(hud.objective, 48f, 96f, paint)

        // FPS Badge (confirms live 60/90/120 Hz pacing)
        paint.color = Color.argb(165, 22, 18, 28)
        rect.set(w - 280f, 28f, w - 165f, 74f)
        canvas.drawRoundRect(rect, 18f, 18f, paint)
        paint.color = if (hud.fps >= 90) Color.rgb(138, 242, 152) else Color.rgb(255, 218, 122)
        paint.textSize = 22f
        paint.typeface = Typeface.DEFAULT_BOLD
        canvas.drawText("${hud.fps} FPS", w - 262f, 59f, paint)

        // Held photo polaroid preview
        hud.holdingPhotoTitle?.let { title ->
            canvas.save()
            val px = cx
            val py = cy + 92f
            canvas.translate(px, py)
            canvas.rotate(hud.holdingPhotoRollDeg)
            paint.color = Color.argb(240, 246, 246, 246)
            rect.set(-130f, -110f, 130f, 110f)
            canvas.drawRoundRect(rect, 10f, 10f, paint)
            paint.color = if (hud.holdingPhotoGrayscale) Color.rgb(142, 142, 146) else Color.rgb(198, 152, 168)
            rect.set(-114f, -94f, 114f, 68f)
            canvas.drawRect(rect, paint)
            paint.color = Color.rgb(38, 36, 42)
            paint.textSize = 20f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(title, 0f, 96f, paint)
            paint.textAlign = Paint.Align.LEFT
            canvas.restore()
        }

        // Interaction prompt chip
        val prompt = when {
            hud.canAlign && hud.holdingPhotoTitle == null -> "Tap ALIGN to snap into 3D"
            hud.holdingPhotoTitle != null -> "Aim & tap PLACE · ROT to tilt"
            hud.interactPrompt != null -> "Tap USE · ${hud.interactPrompt}"
            else -> null
        }
        prompt?.let {
            paint.textSize = 25f
            paint.typeface = Typeface.DEFAULT_BOLD
            val tw = paint.measureText(it)
            paint.color = Color.argb(195, 22, 18, 28)
            rect.set(cx - tw * 0.5f - 28f, cy + 56f, cx + tw * 0.5f + 28f, cy + 106f)
            canvas.drawRoundRect(rect, 22f, 22f, paint)
            paint.color = Color.WHITE
            canvas.drawText(it, cx - tw * 0.5f, cy + 89f, paint)
        }

        // Subtitle bar
        hud.subtitle?.let { sub ->
            paint.textSize = 24f
            paint.typeface = Typeface.DEFAULT
            val tw = paint.measureText(sub)
            paint.color = Color.argb(195, 18, 16, 22)
            rect.set(cx - tw * 0.5f - 26f, h - 104f, cx + tw * 0.5f + 26f, h - 54f)
            canvas.drawRoundRect(rect, 12f, 12f, paint)
            paint.color = Color.WHITE
            canvas.drawText(sub, cx - tw * 0.5f, h - 71f, paint)
        }

        // Battery counter chip
        hud.batteryCountText?.let { text ->
            paint.color = Color.argb(195, 232, 76, 43)
            rect.set(w - 250f, 118f, w - 32f, 166f)
            canvas.drawRoundRect(rect, 14f, 14f, paint)
            paint.color = Color.WHITE
            paint.textSize = 24f
            paint.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText("Batteries: $text", w - 232f, 150f, paint)
        }

        // Shutter / Align flash
        if (hud.shutterFlash > 0.01f) {
            paint.color = Color.argb((hud.shutterFlash * 195).toInt(), 255, 255, 255)
            canvas.drawRect(0f, 0f, w, h, paint)
        }

        // VHS Rewind scanlines overlay
        if (hud.rewindFlash > 0.01f) {
            paint.color = Color.argb((hud.rewindFlash * 100).toInt(), 220, 240, 255)
            var y = 0f
            while (y < h) {
                canvas.drawRect(0f, y, w, y + 6f, paint)
                y += 22f
            }
            paint.color = Color.WHITE
            paint.textSize = 42f
            paint.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText("<< REWIND", 56f, 185f, paint)
        }

        // Teleport fade
        if (hud.teleportFade > 0.01f) {
            paint.color = Color.argb((hud.teleportFade * 220).toInt(), 255, 232, 242)
            canvas.drawRect(0f, 0f, w, h, paint)
        }
    }
}
