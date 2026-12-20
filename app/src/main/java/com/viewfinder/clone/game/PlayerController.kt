package com.viewfinder.clone.game

import kotlin.math.abs

class PlayerController {
    var pos = Vec3(0f, 1.65f, 4.5f)
    var yawDeg = 0f
    var pitchDeg = -4f
    var velY = 0f
    var grounded = true

    private val eyeHeight = 1.65f
    private val radius = 0.42f
    private val moveSpeed = 4.2f
    private val gravity = -16f
    private val jumpVel = 6.2f

    var moveInputX = 0f // strafe [-1, 1]
    var moveInputY = 0f // forward [-1, 1]

    fun reset(spawnPos: Vec3, spawnYaw: Float, spawnPitch: Float) {
        pos = spawnPos.copyVec()
        yawDeg = spawnYaw
        pitchDeg = spawnPitch
        velY = 0f
        grounded = true
        moveInputX = 0f
        moveInputY = 0f
    }

    fun rotate(dYaw: Float, dPitch: Float) {
        yawDeg = (yawDeg + dYaw) % 360f
        pitchDeg = (pitchDeg + dPitch).coerceIn(-75f, 75f)
    }

    fun jump() {
        if (grounded) {
            velY = jumpVel
            grounded = false
        }
    }

    fun forwardVector(): Vec3 = Math3D.forwardFromYawPitch(yawDeg, pitchDeg)

    fun update(dt: Float, entities: List<WorldEntity>) {
        val fwd = Math3D.forwardFromYawPitch(yawDeg, 0f)
        val right = Math3D.rightFromYaw(yawDeg)

        val moveX = (right.x * moveInputX + fwd.x * moveInputY) * moveSpeed * dt
        val moveZ = (right.z * moveInputX + fwd.z * moveInputY) * moveSpeed * dt

        val nextX = pos.x + moveX
        if (!collidesHorizontal(nextX, pos.z, pos.y, entities)) {
            pos.x = nextX
        }
        val nextZ = pos.z + moveZ
        if (!collidesHorizontal(pos.x, nextZ, pos.y, entities)) {
            pos.z = nextZ
        }

        // Floor / stair stepping height check
        var floorY = 0f
        for (e in entities) {
            if (!e.visible || (!e.walkable && e.meshType != MeshType.STAIRS)) continue
            val b = e.getAABB()
            if (b.containsXZ(pos.x, pos.z, pad = 0.25f)) {
                val topY = if (e.meshType == MeshType.STAIRS) {
                    val t = ((pos.z - b.minZ) / maxOf(0.1f, b.maxZ - b.minZ)).coerceIn(0f, 1f)
                    val stairDir = if (e.rot.y in -45f..45f) 1f - t else t
                    b.minY + stairDir * (b.maxY - b.minY)
                } else {
                    b.maxY
                }
                if (topY <= pos.y - eyeHeight + 0.95f && topY > floorY - 0.1f) {
                    floorY = maxOf(floorY, topY)
                }
            }
        }

        velY += gravity * dt
        pos.y += velY * dt
        val targetEyeY = floorY + eyeHeight
        if (pos.y <= targetEyeY) {
            pos.y = targetEyeY
            velY = 0f
            grounded = true
        } else {
            grounded = false
        }

        // Safety clamp in case player falls off a ledge
        if (pos.y < -4f) {
            pos.y = eyeHeight
            velY = 0f
        }
    }

    private fun collidesHorizontal(x: Float, z: Float, eyeY: Float, entities: List<WorldEntity>): Boolean {
        val feetY = eyeY - eyeHeight
        val headY = eyeY + 0.15f
        for (e in entities) {
            if (!e.visible || !e.solid || e.walkable || e.meshType == MeshType.STAIRS) continue
            val b = e.getAABB()
            if (headY < b.minY || feetY > b.maxY - 0.55f) continue
            if (b.containsXZ(x, z, pad = radius)) {
                // Allow stepping smoothly on low trims
                if (abs(b.maxY - feetY) < 0.35f) continue
                return true
            }
        }
        return false
    }
}
