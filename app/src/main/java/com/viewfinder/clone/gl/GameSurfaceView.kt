package com.viewfinder.clone.gl

import android.content.Context
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import kotlin.math.hypot

class GameSurfaceView(
    context: Context,
    val renderer: GameRenderer
) : GLSurfaceView(context) {

    private var movePointerId = -1
    private var lookPointerId = -1
    private var moveOriginX = 0f
    private var moveOriginY = 0f
    private var lastLookX = 0f
    private var lastLookY = 0f

    init {
        setEGLContextClientVersion(3)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val halfW = width * 0.5f
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val idx = event.actionIndex
                val id = event.getPointerId(idx)
                val x = event.getX(idx)
                val y = event.getY(idx)
                if (x < halfW && movePointerId == -1) {
                    movePointerId = id
                    moveOriginX = x
                    moveOriginY = y
                } else if (x >= halfW && lookPointerId == -1) {
                    lookPointerId = id
                    lastLookX = x
                    lastLookY = y
                }
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    val x = event.getX(i)
                    val y = event.getY(i)
                    if (id == movePointerId) {
                        val dx = x - moveOriginX
                        val dy = moveOriginY - y
                        val dist = hypot(dx, dy)
                        val maxR = 120f
                        val scale = if (dist > maxR) maxR / dist else 1f
                        val nx = (dx * scale) / maxR
                        val ny = (dy * scale) / maxR
                        renderer.player.moveInputX = if (kotlin.math.abs(nx) < 0.08f) 0f else nx
                        renderer.player.moveInputY = if (kotlin.math.abs(ny) < 0.08f) 0f else ny
                    } else if (id == lookPointerId) {
                        val dx = x - lastLookX
                        val dy = y - lastLookY
                        lastLookX = x
                        lastLookY = y
                        renderer.player.rotate(dx * 0.22f, -dy * 0.20f)
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val id = event.getPointerId(event.actionIndex)
                if (id == movePointerId || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                    movePointerId = -1
                    renderer.player.moveInputX = 0f
                    renderer.player.moveInputY = 0f
                }
                if (id == lookPointerId || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                    lookPointerId = -1
                }
            }
        }
        return true
    }
}
