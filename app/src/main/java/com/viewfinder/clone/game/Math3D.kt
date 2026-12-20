package com.viewfinder.clone.game

import android.opengl.Matrix
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(var x: Float = 0f, var y: Float = 0f, var z: Float = 0f) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Vec3) = Vec3(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = Vec3(x * s, y * s, z * s)
    fun dot(o: Vec3): Float = x * o.x + y * o.y + z * o.z
    fun length(): Float = sqrt(x * x + y * y + z * z)
    fun normalized(): Vec3 {
        val len = length()
        return if (len > 1e-5f) Vec3(x / len, y / len, z / len) else Vec3(0f, 0f, -1f)
    }
    fun copyVec(): Vec3 = Vec3(x, y, z)
    fun distanceTo(o: Vec3): Float = (this - o).length()
}

data class AABB(
    val minX: Float, val minY: Float, val minZ: Float,
    val maxX: Float, val maxY: Float, val maxZ: Float
) {
    fun containsXZ(x: Float, z: Float, pad: Float = 0f): Boolean =
        x >= minX - pad && x <= maxX + pad && z >= minZ - pad && z <= maxZ + pad

    fun intersects(o: AABB): Boolean =
        minX <= o.maxX && maxX >= o.minX &&
        minY <= o.maxY && maxY >= o.minY &&
        minZ <= o.maxZ && maxZ >= o.minZ
}

object Math3D {
    fun degToRad(d: Float): Float = (d * Math.PI / 180.0).toFloat()

    fun forwardFromYawPitch(yawDeg: Float, pitchDeg: Float): Vec3 {
        val yaw = degToRad(yawDeg)
        val pitch = degToRad(pitchDeg)
        val cosP = cos(pitch)
        return Vec3(
            x = sin(yaw) * cosP,
            y = sin(pitch),
            z = -cos(yaw) * cosP
        ).normalized()
    }

    fun rightFromYaw(yawDeg: Float): Vec3 {
        val yaw = degToRad(yawDeg)
        return Vec3(cos(yaw), 0f, sin(yaw)).normalized()
    }

    fun buildModelMatrix(
        out: FloatArray,
        px: Float, py: Float, pz: Float,
        rxDeg: Float, ryDeg: Float, rzDeg: Float,
        sx: Float, sy: Float, sz: Float
    ) {
        Matrix.setIdentityM(out, 0)
        Matrix.translateM(out, 0, px, py, pz)
        if (ryDeg != 0f) Matrix.rotateM(out, 0, ryDeg, 0f, 1f, 0f)
        if (rxDeg != 0f) Matrix.rotateM(out, 0, rxDeg, 1f, 0f, 0f)
        if (rzDeg != 0f) Matrix.rotateM(out, 0, rzDeg, 0f, 0f, 1f)
        Matrix.scaleM(out, 0, sx, sy, sz)
    }

    fun rayVsBox(origin: Vec3, dir: Vec3, box: AABB, maxDist: Float = 8f): Float? {
        var tMin = 0f
        var tMax = maxDist

        fun slab(o: Float, d: Float, mn: Float, mx: Float): Boolean {
            if (kotlin.math.abs(d) < 1e-6f) return o in mn..mx
            var t1 = (mn - o) / d
            var t2 = (mx - o) / d
            if (t1 > t2) { val tmp = t1; t1 = t2; t2 = tmp }
            tMin = maxOf(tMin, t1)
            tMax = minOf(tMax, t2)
            return tMin <= tMax
        }

        if (!slab(origin.x, dir.x, box.minX, box.maxX)) return null
        if (!slab(origin.y, dir.y, box.minY, box.maxY)) return null
        if (!slab(origin.z, dir.z, box.minZ, box.maxZ)) return null
        return if (tMin >= 0f) tMin else null
    }
}
