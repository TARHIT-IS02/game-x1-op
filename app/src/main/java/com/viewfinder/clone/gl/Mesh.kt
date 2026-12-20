package com.viewfinder.clone.gl

import android.opengl.GLES30
import com.viewfinder.clone.game.MeshType
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.cos
import kotlin.math.sin

class Mesh(vertices: FloatArray) {
    private val vao: Int
    private val vbo: Int
    val vertexCount: Int = vertices.size / 8 // pos(3) + norm(3) + uv(2)

    init {
        val vaos = IntArray(1)
        val vbos = IntArray(1)
        GLES30.glGenVertexArrays(1, vaos, 0)
        GLES30.glGenBuffers(1, vbos, 0)
        vao = vaos[0]
        vbo = vbos[0]

        val buf = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(vertices)
        buf.position(0)

        GLES30.glBindVertexArray(vao)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, vertices.size * 4, buf, GLES30.GL_STATIC_DRAW)

        val stride = 8 * 4
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, stride, 0)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, stride, 3 * 4)
        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 2, GLES30.GL_FLOAT, false, stride, 6 * 4)
        GLES30.glBindVertexArray(0)
    }

    fun draw() {
        GLES30.glBindVertexArray(vao)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, vertexCount)
        GLES30.glBindVertexArray(0)
    }

    companion object {
        fun buildLibrary(): Map<MeshType, Mesh> {
            val map = mutableMapOf<MeshType, Mesh>()
            map[MeshType.BOX] = createBox()
            map[MeshType.PLANE] = createPlane()
            map[MeshType.CYLINDER] = createCylinder(16)
            map[MeshType.ROOF_PYRAMID] = createTieredRoof()
            map[MeshType.STAIRS] = createStairs(9)
            map[MeshType.TREE_CANOPY] = createBlossomCanopy()
            map[MeshType.CAT] = createCat()
            map[MeshType.TELEPORTER] = createTeleporter()
            map[MeshType.PEDESTAL_CAMERA] = createPedestalCamera()
            map[MeshType.BATTERY] = createBattery()
            map[MeshType.CIRCUIT_PAD] = createBox()
            map[MeshType.SLAT_WALL] = createSlattedWall()
            map[MeshType.FENCE_PANEL] = createFencePanel()
            return map
        }

        private fun addTri(out: MutableList<Float>, x1: Float, y1: Float, z1: Float, u1: Float, v1: Float,
                           x2: Float, y2: Float, z2: Float, u2: Float, v2: Float,
                           x3: Float, y3: Float, z3: Float, u3: Float, v3: Float,
                           nx: Float, ny: Float, nz: Float) {
            out.addAll(listOf(x1, y1, z1, nx, ny, nz, u1, v1))
            out.addAll(listOf(x2, y2, z2, nx, ny, nz, u2, v2))
            out.addAll(listOf(x3, y3, z3, nx, ny, nz, u3, v3))
        }

        private fun addQuad(out: MutableList<Float>,
                            x1: Float, y1: Float, z1: Float,
                            x2: Float, y2: Float, z2: Float,
                            x3: Float, y3: Float, z3: Float,
                            x4: Float, y4: Float, z4: Float,
                            nx: Float, ny: Float, nz: Float) {
            addTri(out, x1, y1, z1, 0f, 0f, x2, y2, z2, 1f, 0f, x3, y3, z3, 1f, 1f, nx, ny, nz)
            addTri(out, x1, y1, z1, 0f, 0f, x3, y3, z3, 1f, 1f, x4, y4, z4, 0f, 1f, nx, ny, nz)
        }

        private fun addUnitBox(out: MutableList<Float>, cx: Float = 0f, cy: Float = 0f, cz: Float = 0f,
                               sx: Float = 1f, sy: Float = 1f, sz: Float = 1f) {
            val hx = sx * 0.5f; val hy = sy * 0.5f; val hz = sz * 0.5f
            val x0 = cx - hx; val x1 = cx + hx
            val y0 = cy - hy; val y1 = cy + hy
            val z0 = cz - hz; val z1 = cz + hz
            addQuad(out, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0f, 0f, 1f)
            addQuad(out, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0f, 0f, -1f)
            addQuad(out, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1f, 0f, 0f)
            addQuad(out, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1f, 0f, 0f)
            addQuad(out, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0f, 1f, 0f)
            addQuad(out, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0f, -1f, 0f)
        }

        private fun createBox(): Mesh {
            val o = mutableListOf<Float>()
            addUnitBox(o)
            return Mesh(o.toFloatArray())
        }

        private fun createPlane(): Mesh {
            val o = mutableListOf<Float>()
            addQuad(o, -0.5f, -0.5f, 0f, 0.5f, -0.5f, 0f, 0.5f, 0.5f, 0f, -0.5f, 0.5f, 0f, 0f, 0f, 1f)
            addQuad(o, 0.5f, -0.5f, 0f, -0.5f, -0.5f, 0f, -0.5f, 0.5f, 0f, 0.5f, 0.5f, 0f, 0f, 0f, -1f)
            return Mesh(o.toFloatArray())
        }

        private fun createCylinder(segs: Int): Mesh {
            val o = mutableListOf<Float>()
            for (i in 0 until segs) {
                val a0 = (i.toDouble() / segs * Math.PI * 2.0)
                val a1 = ((i + 1).toDouble() / segs * Math.PI * 2.0)
                val x0 = (cos(a0) * 0.5).toFloat(); val z0 = (sin(a0) * 0.5).toFloat()
                val x1 = (cos(a1) * 0.5).toFloat(); val z1 = (sin(a1) * 0.5).toFloat()
                val nx = (cos((a0 + a1) * 0.5)).toFloat(); val nz = (sin((a0 + a1) * 0.5)).toFloat()
                addQuad(o, x0, -0.5f, z0, x1, -0.5f, z1, x1, 0.5f, z1, x0, 0.5f, z0, nx, 0f, nz)
                addTri(o, 0f, 0.5f, 0f, 0.5f, 0.5f, x1, 0.5f, z1, 1f, 0f, x0, 0.5f, z0, 0f, 0f, 0f, 1f, 0f)
                addTri(o, 0f, -0.5f, 0f, 0.5f, 0.5f, x0, -0.5f, z0, 0f, 0f, x1, -0.5f, z1, 1f, 0f, 0f, -1f, 0f)
            }
            return Mesh(o.toFloatArray())
        }

        // Tiered traditional Japanese tea-house roof with eaves
        private fun createTieredRoof(): Mesh {
            val o = mutableListOf<Float>()
            addUnitBox(o, 0f, -0.42f, 0f, 1.06f, 0.14f, 1.06f) // overhanging eave trim
            addTri(o, -0.5f, -0.35f, 0.5f, 0f, 0f, 0.5f, -0.35f, 0.5f, 1f, 0f, 0f, 0.35f, 0f, 0.5f, 1f, 0f, 0.6f, 0.8f)
            addTri(o, 0.5f, -0.35f, 0.5f, 0f, 0f, 0.5f, -0.35f, -0.5f, 1f, 0f, 0f, 0.35f, 0f, 0.5f, 1f, 0.8f, 0.6f, 0f)
            addTri(o, 0.5f, -0.35f, -0.5f, 0f, 0f, -0.5f, -0.35f, -0.5f, 1f, 0f, 0f, 0.35f, 0f, 0.5f, 1f, 0f, 0.6f, -0.8f)
            addTri(o, -0.5f, -0.35f, -0.5f, 0f, 0f, -0.5f, -0.35f, 0.5f, 1f, 0f, 0f, 0.35f, 0f, 0.5f, 1f, -0.8f, 0.6f, 0f)
            addUnitBox(o, 0f, 0.36f, 0f, 0.42f, 0.12f, 0.14f) // ridge cap
            return Mesh(o.toFloatArray())
        }

        // Clustered blossom tree canopy (organic multi-puff volume)
        private fun createBlossomCanopy(): Mesh {
            val o = mutableListOf<Float>()
            addUnitBox(o, 0f, 0.0f, 0f, 0.68f, 0.62f, 0.68f)
            addUnitBox(o, -0.32f, -0.06f, 0.12f, 0.48f, 0.44f, 0.48f)
            addUnitBox(o, 0.32f, -0.04f, -0.10f, 0.50f, 0.46f, 0.48f)
            addUnitBox(o, 0.04f, 0.28f, 0.02f, 0.48f, 0.40f, 0.48f)
            addUnitBox(o, -0.08f, -0.08f, -0.30f, 0.44f, 0.42f, 0.44f)
            addUnitBox(o, 0.10f, -0.08f, 0.30f, 0.44f, 0.42f, 0.44f)
            return Mesh(o.toFloatArray())
        }

        // Talking striped cat (CAIT) silhouette matching 1:35 in video
        private fun createCat(): Mesh {
            val o = mutableListOf<Float>()
            addUnitBox(o, 0f, -0.18f, 0f, 0.46f, 0.38f, 0.72f) // body
            addUnitBox(o, 0f, 0.18f, 0.24f, 0.38f, 0.34f, 0.34f) // head
            addUnitBox(o, -0.13f, 0.40f, 0.24f, 0.10f, 0.14f, 0.10f) // left ear
            addUnitBox(o, 0.13f, 0.40f, 0.24f, 0.10f, 0.14f, 0.10f) // right ear
            addUnitBox(o, 0.0f, 0.04f, -0.44f, 0.10f, 0.36f, 0.12f) // curled tail
            addUnitBox(o, -0.16f, -0.42f, 0.22f, 0.11f, 0.18f, 0.12f) // front left paw
            addUnitBox(o, 0.16f, -0.42f, 0.22f, 0.11f, 0.18f, 0.12f) // front right paw
            return Mesh(o.toFloatArray())
        }

        // Dual-terminal battery matching 2:08 in video
        private fun createBattery(): Mesh {
            val o = mutableListOf<Float>()
            addUnitBox(o, 0f, -0.06f, 0f, 0.86f, 0.82f, 0.62f) // body
            addUnitBox(o, 0f, 0.38f, 0f, 0.90f, 0.10f, 0.66f) // top cap
            addUnitBox(o, -0.22f, 0.48f, 0f, 0.18f, 0.12f, 0.18f) // red + post
            addUnitBox(o, 0.22f, 0.48f, 0f, 0.18f, 0.12f, 0.18f) // blue - post
            return Mesh(o.toFloatArray())
        }

        private fun createStairs(steps: Int): Mesh {
            val o = mutableListOf<Float>()
            val sh = 1f / steps
            val sd = 1f / steps
            for (i in 0 until steps) {
                val h = (i + 1) * sh
                val cz = 0.5f - (i + 0.5f) * sd
                addUnitBox(o, 0f, -0.5f + h * 0.5f, cz, 1f, h, sd)
            }
            // Side handrail posts
            addUnitBox(o, -0.48f, 0.0f, 0.0f, 0.05f, 0.95f, 1.0f)
            return Mesh(o.toFloatArray())
        }

        // Teleporter booth with footprint base, handlebars, and round hood
        private fun createTeleporter(): Mesh {
            val o = mutableListOf<Float>()
            addUnitBox(o, 0f, -0.44f, 0f, 1.02f, 0.12f, 1.04f) // standing pad
            addUnitBox(o, -0.44f, -0.04f, 0f, 0.10f, 0.72f, 0.16f) // left bar
            addUnitBox(o, 0.44f, -0.04f, 0f, 0.10f, 0.72f, 0.16f) // right bar
            addUnitBox(o, 0f, 0.02f, -0.34f, 0.72f, 0.86f, 0.24f) // rear column
            addUnitBox(o, 0f, 0.36f, -0.22f, 0.78f, 0.26f, 0.42f) // top round viewer housing
            return Mesh(o.toFloatArray())
        }

        // Orange pedestal camera with bellows and film counter head
        private fun createPedestalCamera(): Mesh {
            val o = mutableListOf<Float>()
            addUnitBox(o, 0f, -0.46f, 0f, 0.42f, 0.08f, 0.42f) // base plate
            addUnitBox(o, 0f, -0.14f, 0f, 0.14f, 0.62f, 0.14f) // vertical stand post
            addUnitBox(o, 0f, 0.28f, 0f, 0.56f, 0.34f, 0.48f) // bright orange body
            addUnitBox(o, 0.16f, 0.48f, -0.08f, 0.22f, 0.10f, 0.22f) // top yellow flash
            addUnitBox(o, 0f, 0.28f, -0.30f, 0.24f, 0.22f, 0.16f) // lens bellows
            return Mesh(o.toFloatArray())
        }

        // Slatted timber wall matching 0:00 in video
        private fun createSlattedWall(): Mesh {
            val o = mutableListOf<Float>()
            val count = 7
            for (i in 0 until count) {
                val x = -0.46f + i * (0.92f / (count - 1))
                addUnitBox(o, x, 0f, 0f, 0.11f, 1.0f, 0.85f)
            }
            return Mesh(o.toFloatArray())
        }

        private fun createFencePanel(): Mesh {
            val o = mutableListOf<Float>()
            addUnitBox(o, 0f, 0.46f, 0f, 1f, 0.07f, 0.38f)
            addUnitBox(o, 0f, 0.0f, 0f, 1f, 0.06f, 0.30f)
            addUnitBox(o, 0f, -0.46f, 0f, 1f, 0.07f, 0.38f)
            for (i in -3..3) {
                addUnitBox(o, i * 0.14f, 0f, 0f, 0.045f, 0.96f, 0.35f)
            }
            return Mesh(o.toFloatArray())
        }
    }
}
