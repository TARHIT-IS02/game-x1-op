package com.viewfinder.clone.gl

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.opengl.GLES30
import android.opengl.GLUtils
import com.viewfinder.clone.game.TexType
import kotlin.math.abs
import kotlin.math.sin

object TextureFactory {
    private const val SIZE = 256

    fun createAll(): Map<TexType, Int> {
        val map = mutableMapOf<TexType, Int>()
        for (t in TexType.entries) {
            val bmp = buildBitmap(t)
            map[t] = upload(bmp)
            bmp.recycle()
        }
        return map
    }

    private fun upload(bitmap: Bitmap): Int {
        val ids = IntArray(1)
        GLES30.glGenTextures(1, ids, 0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, ids[0])
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR_MIPMAP_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_REPEAT)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_REPEAT)
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
        return ids[0]
    }

    private fun buildBitmap(type: TexType): Bitmap {
        val bmp = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        when (type) {
            TexType.TERRACOTTA_TILE -> {
                c.drawColor(Color.rgb(218, 166, 152))
                p.color = Color.rgb(184, 132, 120)
                p.strokeWidth = 5f
                val step = SIZE / 4
                for (i in 0..4) {
                    val v = (i * step).toFloat()
                    c.drawLine(v, 0f, v, SIZE.toFloat(), p)
                    c.drawLine(0f, v, SIZE.toFloat(), v, p)
                }
            }
            TexType.PINK_PLASTER -> {
                c.drawColor(Color.rgb(232, 186, 188))
                p.color = Color.rgb(215, 165, 170)
                for (y in 0 until SIZE step 16) {
                    for (x in 0 until SIZE step 24) {
                        val shade = ((x * 7 + y * 13) % 18) - 9
                        p.color = Color.rgb(228 + shade, 182 + shade, 184 + shade)
                        c.drawRect(x.toFloat(), y.toFloat(), (x + 24).toFloat(), (y + 16).toFloat(), p)
                    }
                }
            }
            TexType.WOOD_SLAT -> {
                c.drawColor(Color.rgb(154, 102, 86))
                p.color = Color.rgb(92, 54, 46)
                p.strokeWidth = 6f
                for (i in 0 until SIZE step 28) {
                    c.drawLine(i.toFloat(), 0f, i.toFloat(), SIZE.toFloat(), p)
                }
            }
            TexType.BAMBOO -> {
                c.drawColor(Color.rgb(196, 198, 168))
                p.color = Color.rgb(142, 146, 118)
                p.strokeWidth = 5f
                for (i in 0 until SIZE step 24) {
                    c.drawLine(i.toFloat(), 0f, i.toFloat(), SIZE.toFloat(), p)
                }
                p.strokeWidth = 3f
                for (y in 32 until SIZE step 64) {
                    c.drawLine(0f, y.toFloat(), SIZE.toFloat(), y.toFloat(), p)
                }
            }
            TexType.BRICK_PATH -> {
                c.drawColor(Color.rgb(104, 138, 92))
                for (row in 0 until 8) {
                    val y = row * 32f
                    val off = if (row % 2 == 0) 0f else 32f
                    for (col in -1 until 5) {
                        val x = col * 64f + off
                        p.color = if ((row + col) % 2 == 0) Color.rgb(158, 112, 92) else Color.rgb(140, 98, 84)
                        c.drawRect(x + 3f, y + 3f, x + 61f, y + 29f, p)
                    }
                }
            }
            TexType.GRASS_GREEN -> {
                c.drawColor(Color.rgb(92, 168, 96))
                p.color = Color.rgb(66, 138, 72)
                for (i in 0..180) {
                    val x = (i * 37 % SIZE).toFloat()
                    val y = (i * 53 % SIZE).toFloat()
                    c.drawLine(x, y, x + (i % 7 - 3), y - 16f, p)
                }
            }
            TexType.GRASS_BLUE -> {
                c.drawColor(Color.rgb(122, 152, 186))
                p.color = Color.rgb(92, 118, 154)
                for (i in 0..180) {
                    val x = (i * 29 % SIZE).toFloat()
                    val y = (i * 47 % SIZE).toFloat()
                    c.drawLine(x, y, x + (i % 7 - 3), y - 16f, p)
                }
            }
            TexType.DARK_TEAL_WOOD -> {
                c.drawColor(Color.rgb(58, 88, 92))
                p.color = Color.rgb(42, 66, 70)
                p.strokeWidth = 4f
                for (i in 0 until SIZE step 20) {
                    c.drawLine(i.toFloat(), 0f, i.toFloat(), SIZE.toFloat(), p)
                }
            }
            TexType.BLOSSOM_PURPLE -> {
                c.drawColor(Color.rgb(186, 128, 198))
                for (i in 0..120) {
                    val x = (i * 43 % SIZE).toFloat()
                    val y = (i * 61 % SIZE).toFloat()
                    p.color = if (i % 2 == 0) Color.rgb(218, 158, 224) else Color.rgb(154, 96, 174)
                    c.drawCircle(x, y, 10f + (i % 6), p)
                }
            }
            TexType.MOUNTAIN_BW -> {
                c.drawColor(Color.rgb(232, 232, 232))
                val path = android.graphics.Path()
                path.moveTo(0f, SIZE.toFloat())
                for (x in 0..SIZE step 8) {
                    val h = SIZE * 0.56f - abs(sin(x * 0.025f)) * 90f
                    path.lineTo(x.toFloat(), h)
                }
                path.lineTo(SIZE.toFloat(), SIZE.toFloat())
                path.close()
                p.color = Color.rgb(138, 138, 138)
                c.drawPath(path, p)
                p.color = Color.rgb(245, 245, 245)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 10f
                c.drawRect(5f, 5f, SIZE - 5f, SIZE - 5f, p)
            }
            TexType.STICKY_NOTE -> {
                c.drawColor(Color.rgb(168, 214, 92))
                p.color = Color.rgb(72, 92, 42)
                p.strokeWidth = 6f
                for (i in 0..3) {
                    val y = 64f + i * 38f
                    c.drawLine(36f, y, SIZE - 36f - (i % 2) * 32f, y, p)
                }
            }
            TexType.CIRCUIT_PAD -> {
                c.drawColor(Color.rgb(26, 30, 34))
                p.color = Color.rgb(72, 214, 218)
                p.strokeWidth = 5f
                p.style = Paint.Style.STROKE
                for (i in 1..5) {
                    val r = i * 24f
                    c.drawRect(r, r, SIZE - r, SIZE - r, p)
                }
                p.color = Color.rgb(232, 76, 43)
                p.strokeWidth = 16f
                c.drawRect(8f, 8f, SIZE - 8f, SIZE - 8f, p)
            }
            TexType.CAMERA_ORANGE -> {
                c.drawColor(Color.rgb(232, 76, 43))
                p.color = Color.rgb(42, 36, 42)
                c.drawCircle(SIZE * 0.5f, SIZE * 0.45f, 44f, p)
                p.color = Color.rgb(244, 208, 72)
                c.drawRect(32f, 24f, 88f, 56f, p)
            }
            TexType.BATTERY_RED -> {
                c.drawColor(Color.rgb(198, 56, 54))
                p.color = Color.rgb(44, 48, 56)
                c.drawRect(0f, 0f, SIZE.toFloat(), 58f, p)
                p.color = Color.rgb(225, 68, 68)
                c.drawCircle(80f, 29f, 18f, p)
                p.color = Color.rgb(72, 168, 224)
                c.drawCircle(176f, 29f, 18f, p)
            }
            TexType.CAT_STRIPED -> {
                c.drawColor(Color.rgb(232, 228, 224))
                p.color = Color.rgb(58, 62, 68)
                for (y in 0 until SIZE step 32) {
                    c.drawRect(0f, y.toFloat(), SIZE.toFloat(), (y + 14).toFloat(), p)
                }
            }
            TexType.GRAYSCALE_STONE -> {
                c.drawColor(Color.rgb(206, 206, 208))
                p.color = Color.rgb(154, 154, 158)
                p.strokeWidth = 4f
                for (i in 0..4) {
                    val v = i * (SIZE / 4f)
                    c.drawLine(v, 0f, v, SIZE.toFloat(), p)
                    c.drawLine(0f, v, SIZE.toFloat(), v, p)
                }
            }
        }
        return bmp
    }
}
