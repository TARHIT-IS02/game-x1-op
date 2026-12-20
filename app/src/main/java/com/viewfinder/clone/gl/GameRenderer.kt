package com.viewfinder.clone.gl

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.viewfinder.clone.audio.SoundEngine
import com.viewfinder.clone.game.*
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.acos
import kotlin.math.sin

class GameRenderer(
    private val sound: SoundEngine,
    private val onHudUpdate: (HudSnapshot) -> Unit
) : GLSurfaceView.Renderer {

    private lateinit var worldShader: ShaderProgram
    private lateinit var skyShader: ShaderProgram
    private lateinit var meshes: Map<MeshType, Mesh>
    private lateinit var textures: Map<TexType, Int>
    private var skyVao = 0

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    val player = PlayerController()
    private val rewind = RewindSystem()

    private var currentLevel = LevelBuilder.build(LevelId.OPEN_WORLD)
    private var entities = currentLevel.entities
    private var puzzles = currentLevel.puzzles

    private var heldPhoto: PhotoCard? = null
    private var heldBattery: WorldEntity? = null
    private var placedBatteries = 0
    private var activeSubtitle: String? = null
    private var subtitleTimer = 0f

    private var shutterFlash = 0f
    private var rewindFlash = 0f
    private var teleportFade = 0f
    private var levelCleared = false

    private var lastTimeNs = System.nanoTime()
    private var elapsedSec = 0f
    private var hudTimer = 0f
    private var fpsFrames = 0
    private var fpsTimer = 0f
    private var currentFps = 120

    @Volatile var pendingLoadLevel: LevelId? = null
    @Volatile var pendingInteract = false
    @Volatile var pendingAlignOrPlace = false
    @Volatile var pendingRewind = false
    @Volatile var pendingRotatePhoto = 0f
    @Volatile var pendingJump = false

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

        worldShader = ShaderProgram(ShaderProgram.WORLD_VS, ShaderProgram.WORLD_FS)
        skyShader = ShaderProgram(ShaderProgram.SKY_VS, ShaderProgram.SKY_FS)
        meshes = Mesh.buildLibrary()
        textures = TextureFactory.createAll()
        skyVao = createSkyQuad()

        loadLevel(LevelId.OPEN_WORLD)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        val aspect = width.toFloat() / maxOf(1, height).toFloat()
        Matrix.perspectiveM(projMatrix, 0, 62f, aspect, 0.1f, 100f)
    }

    private fun createSkyQuad(): Int {
        val verts = floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, -1f, 1f, 1f, -1f, 1f, 1f)
        val vaos = IntArray(1)
        val vbos = IntArray(1)
        GLES30.glGenVertexArrays(1, vaos, 0)
        GLES30.glGenBuffers(1, vbos, 0)
        val buf = ByteBuffer.allocateDirect(verts.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().put(verts)
        buf.position(0)
        GLES30.glBindVertexArray(vaos[0])
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbos[0])
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, verts.size * 4, buf, GLES30.GL_STATIC_DRAW)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 8, 0)
        GLES30.glBindVertexArray(0)
        return vaos[0]
    }

    fun loadLevel(id: LevelId) {
        currentLevel = LevelBuilder.build(id)
        entities = currentLevel.entities
        puzzles = currentLevel.puzzles
        player.reset(currentLevel.spawnPos, currentLevel.spawnYaw, currentLevel.spawnPitch)
        heldPhoto = null
        heldBattery = null
        placedBatteries = 0
        levelCleared = false
        rewind.clear()
        showSubtitle(currentLevel.introSubtitle, 4.5f)
        pushSnapshot()
    }

    private fun showSubtitle(text: String?, seconds: Float = 3.8f) {
        if (text.isNullOrBlank()) return
        activeSubtitle = text
        subtitleTimer = seconds
    }

    private fun pushSnapshot() {
        rewind.push(
            WorldSnapshot(
                playerPos = player.pos.copyVec(),
                playerYaw = player.yawDeg,
                playerPitch = player.pitchDeg,
                entities = entities.map { it.deepCopy() },
                puzzles = puzzles.map { it.deepCopy() },
                heldPhoto = heldPhoto?.deepCopy(),
                heldBattery = heldBattery?.deepCopy(),
                placedBatteries = placedBatteries,
                subtitle = activeSubtitle
            )
        )
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastTimeNs) / 1e9f).coerceIn(0.0005f, 0.033f)
        lastTimeNs = now
        elapsedSec += dt

        fpsFrames += 1
        fpsTimer += dt
        if (fpsTimer >= 0.5f) {
            currentFps = (fpsFrames / fpsTimer).toInt()
            fpsFrames = 0
            fpsTimer = 0f
        }

        pendingLoadLevel?.let { pendingLoadLevel = null; loadLevel(it) }
        if (pendingJump) { pendingJump = false; player.jump() }
        if (pendingRotatePhoto != 0f) {
            heldPhoto?.let { it.rollDeg = (it.rollDeg + pendingRotatePhoto) % 360f }
            pendingRotatePhoto = 0f
        }
        if (pendingRewind) { pendingRewind = false; triggerRewind() }
        if (pendingAlignOrPlace) { pendingAlignOrPlace = false; handleAlignOrPlace() }
        if (pendingInteract) { pendingInteract = false; handleInteract() }

        player.update(dt, entities)
        updateTimers(dt)

        val focusTarget = findLookedEntity()
        val (bestPuzzle, alignScore) = evaluateAlignments()

        // Draw Sky Dome with drifting clouds & horizon mountains
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        skyShader.use()
        GLES30.glUniform3fv(skyShader.uniform("uTopColor"), 1, currentLevel.skyTop, 0)
        GLES30.glUniform3fv(skyShader.uniform("uBottomColor"), 1, currentLevel.skyBottom, 0)
        GLES30.glUniform1f(skyShader.uniform("uTime"), elapsedSec)
        GLES30.glBindVertexArray(skyVao)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 6)
        GLES30.glBindVertexArray(0)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)

        // Camera view
        val fwd = player.forwardVector()
        Matrix.setLookAtM(
            viewMatrix, 0,
            player.pos.x, player.pos.y + (if (player.moveInputX != 0f || player.moveInputY != 0f) sin(elapsedSec * 9.5f) * 0.035f else 0f), player.pos.z,
            player.pos.x + fwd.x, player.pos.y + fwd.y, player.pos.z + fwd.z,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        // Draw World Entities with Blinn-Phong lighting & subtle animations
        worldShader.use()
        GLES30.glUniform3f(worldShader.uniform("uCamPos"), player.pos.x, player.pos.y, player.pos.z)
        GLES30.glUniform3f(worldShader.uniform("uLightDir"), 0.50f, 0.85f, 0.42f)
        GLES30.glUniform3fv(worldShader.uniform("uFogColor"), 1, currentLevel.skyBottom, 0)

        for (e in entities) {
            if (!e.visible) continue
            val mesh = meshes[e.meshType] ?: continue
            val texId = textures[e.texType] ?: continue

            val swayZ = when (e.meshType) {
                MeshType.TREE_CANOPY -> sin(elapsedSec * 1.4f + e.pos.x) * 1.8f
                MeshType.CAT -> sin(elapsedSec * 3.0f) * 2.5f
                else -> 0f
            }
            val bobY = if (e.interactType == InteractType.PICKUP_PHOTO) sin(elapsedSec * 2.2f) * 0.03f else 0f

            Math3D.buildModelMatrix(
                modelMatrix,
                e.pos.x, e.pos.y + bobY, e.pos.z,
                e.rot.x, e.rot.y, e.rot.z + swayZ,
                e.scale.x, e.scale.y, e.scale.z
            )
            Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

            GLES30.glUniformMatrix4fv(worldShader.uniform("uMVP"), 1, false, mvpMatrix, 0)
            GLES30.glUniformMatrix4fv(worldShader.uniform("uModel"), 1, false, modelMatrix, 0)
            GLES30.glUniform4fv(worldShader.uniform("uTint"), 1, e.colorTint, 0)
            GLES30.glUniform1f(worldShader.uniform("uGrayscale"), if (e.grayscale) 1f else 0f)
            val pulse = if (e === focusTarget) 0.16f + 0.07f * sin(elapsedSec * 7f) else 0f
            GLES30.glUniform1f(worldShader.uniform("uPulse"), pulse)
            val spec = when (e.meshType) {
                MeshType.TELEPORTER, MeshType.PEDESTAL_CAMERA, MeshType.BATTERY, MeshType.CIRCUIT_PAD -> 0.42f
                MeshType.BOX -> 0.12f
                else -> 0.08f
            }
            GLES30.glUniform1f(worldShader.uniform("uSpecStrength"), spec)

            GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texId)
            GLES30.glUniform1i(worldShader.uniform("uTex"), 0)

            mesh.draw()
        }

        // Held battery preview
        heldBattery?.let { b ->
            val hPos = player.pos + fwd * 1.15f + Vec3(0.32f, -0.35f, 0f)
            Math3D.buildModelMatrix(modelMatrix, hPos.x, hPos.y, hPos.z, 0f, -player.yawDeg, 0f, 0.42f, 0.56f, 0.42f)
            Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
            GLES30.glUniformMatrix4fv(worldShader.uniform("uMVP"), 1, false, mvpMatrix, 0)
            GLES30.glUniformMatrix4fv(worldShader.uniform("uModel"), 1, false, modelMatrix, 0)
            GLES30.glUniform4fv(worldShader.uniform("uTint"), 1, b.colorTint, 0)
            GLES30.glUniform1f(worldShader.uniform("uGrayscale"), if (b.grayscale) 1f else 0f)
            GLES30.glUniform1f(worldShader.uniform("uPulse"), 0.09f)
            GLES30.glUniform1f(worldShader.uniform("uSpecStrength"), 0.45f)
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, textures[b.texType] ?: 0)
            meshes[MeshType.BATTERY]?.draw()
        }

        // High-frequency HUD update (25 Hz)
        hudTimer += dt
        if (hudTimer >= 0.04f) {
            hudTimer = 0f
            val camObj = entities.firstOrNull { it.interactType == InteractType.PEDESTAL_CAMERA && it.visible }
            onHudUpdate(
                HudSnapshot(
                    levelNumber = currentLevel.id.number,
                    levelTitle = currentLevel.id.title,
                    objective = currentLevel.objective,
                    interactPrompt = focusTarget?.interactLabel,
                    canAlign = bestPuzzle != null && alignScore >= 0.72f,
                    alignProgress = alignScore,
                    holdingPhotoTitle = heldPhoto?.title,
                    holdingPhotoGrayscale = heldPhoto?.grayscale ?: false,
                    holdingPhotoRollDeg = heldPhoto?.rollDeg ?: 0f,
                    holdingBattery = heldBattery != null,
                    cameraShotsLeft = camObj?.shotCount,
                    batteryCountText = if (currentLevel.requiredBatteries > 0) "$placedBatteries / ${currentLevel.requiredBatteries}" else null,
                    subtitle = activeSubtitle,
                    rewinding = rewindFlash > 0.1f,
                    rewindFlash = rewindFlash,
                    shutterFlash = shutterFlash,
                    teleportFade = teleportFade,
                    levelCleared = levelCleared,
                    rewindStackSize = rewind.size(),
                    fps = currentFps,
                    rainEnabled = currentLevel.id == LevelId.LEVEL_1_PAVILION || currentLevel.id == LevelId.OPEN_WORLD,
                    joyX = player.moveInputX,
                    joyY = player.moveInputY,
                    joyActive = (player.moveInputX != 0f || player.moveInputY != 0f)
                )
            )
        }
    }

    private fun updateTimers(dt: Float) {
        if (subtitleTimer > 0f) {
            subtitleTimer -= dt
            if (subtitleTimer <= 0f) activeSubtitle = null
        }
        shutterFlash = maxOf(0f, shutterFlash - dt * 3.0f)
        rewindFlash = maxOf(0f, rewindFlash - dt * 2.4f)
        teleportFade = maxOf(0f, teleportFade - dt * 1.4f)
    }

    private fun evaluateAlignments(): Pair<AlignmentPuzzle?, Float> {
        var best: AlignmentPuzzle? = null
        var bestScore = 0f
        val fwd = player.forwardVector()

        for (p in puzzles) {
            if (p.solved) continue
            val posDist = player.pos.distanceTo(p.targetPos)
            val targetDir = Math3D.forwardFromYawPitch(p.targetYaw, p.targetPitch)
            val dot = fwd.dot(targetDir).coerceIn(-1f, 1f)
            val angleDeg = Math.toDegrees(acos(dot.toDouble())).toFloat()

            val posScore = (1f - (posDist / (p.posTolerance * 1.7f))).coerceIn(0f, 1f)
            val angScore = (1f - (angleDeg / (p.angleToleranceDeg * 1.8f))).coerceIn(0f, 1f)
            val score = (posScore * 0.45f + angScore * 0.55f).coerceIn(0f, 1f)
            if (score > bestScore) {
                bestScore = score
                best = p
            }
        }
        return best to bestScore
    }

    private fun handleAlignOrPlace() {
        val photo = heldPhoto
        if (photo != null) {
            pushSnapshot()
            val placePos = player.pos + player.forwardVector() * 4.2f
            val floorPos = Vec3(placePos.x, maxOf(0.8f, player.pos.y - 0.1f), placePos.z)

            if (photo.erasesInFront) {
                for (e in entities) {
                    if (!e.visible || !e.erasableByPhoto) continue
                    if (e.pos.distanceTo(floorPos) <= photo.eraseRadius) {
                        e.visible = false
                        e.solid = false
                    }
                }
            }
            for ((idx, t) in photo.spawnTemplates.withIndex()) {
                entities.add(
                    WorldEntity(
                        id = "${photo.id}_${elapsedSec}_$idx",
                        meshType = t.meshType,
                        texType = t.texType,
                        pos = floorPos + t.localOffset,
                        rot = Vec3(t.rot.x, t.rot.y - player.yawDeg, t.rot.z + photo.rollDeg),
                        scale = t.scale,
                        colorTint = t.tint.copyOf(),
                        solid = t.solid,
                        walkable = t.walkable,
                        visible = true,
                        grayscale = t.grayscale,
                        erasableByPhoto = false,
                        interactType = t.interactType,
                        interactLabel = t.interactLabel,
                        isDuplicateBattery = t.isDuplicateBattery
                    )
                )
            }
            shutterFlash = 0.85f
            sound.playSnapChime()
            showSubtitle(photo.subtitleOnPlace ?: "Photo placed into reality!", 3.6f)
            heldPhoto = null
            return
        }

        val (puzzle, score) = evaluateAlignments()
        if (puzzle != null && score >= 0.65f) {
            pushSnapshot()
            puzzle.solved = true
            entities.filter { it.groupId == puzzle.groupToReveal }.forEach {
                it.visible = true
                if (it.interactType == InteractType.NONE) it.solid = true
            }
            puzzle.groupToHide?.let { hideId ->
                entities.filter { it.groupId == hideId }.forEach {
                    it.visible = false
                    it.solid = false
                }
            }
            shutterFlash = 0.65f
            sound.playSnapChime()
            showSubtitle(puzzle.subtitleOnSolve ?: "Aligned!", 4.0f)
        } else {
            showSubtitle("Adjust your angle & position to line up the cutout.", 2.2f)
        }
    }

    private fun handleInteract() {
        val target = findLookedEntity()
        if (target == null) {
            heldBattery?.let { b ->
                pushSnapshot()
                val dropPos = player.pos + player.forwardVector() * 1.8f
                b.pos = Vec3(dropPos.x, maxOf(0.55f, player.pos.y - 1.1f), dropPos.z)
                b.visible = true
                entities.add(b)
                heldBattery = null
                sound.playClick()
                showSubtitle("Battery placed. Use the camera to duplicate it!", 2.8f)
            }
            return
        }

        when (target.interactType) {
            InteractType.PICKUP_PHOTO -> {
                pushSnapshot()
                heldPhoto = target.photoPayload?.deepCopy()
                target.visible = false
                sound.playClick()
                showSubtitle("Holding ${heldPhoto?.title}. Aim at the fence/wall and tap PLACE!", 3.8f)
            }
            InteractType.PEDESTAL_CAMERA -> {
                if (target.shotCount <= 0) {
                    showSubtitle("Out of film on this camera.", 2.0f)
                    return
                }
                pushSnapshot()
                target.shotCount -= 1
                target.interactLabel = "Use Camera (${target.shotCount} shots)"
                shutterFlash = 1.0f
                sound.playShutter()

                val nearbyBat = entities.firstOrNull {
                    it.visible && it.interactType == InteractType.PICKUP_BATTERY &&
                        it.pos.distanceTo(player.pos) < 8.5f
                }
                if (currentLevel.id == LevelId.LEVEL_6_BATTERIES && (heldBattery != null || (nearbyBat != null && placedBatteries == 0 && entities.any { it.id.startsWith("bridge_photo") }))) {
                    heldPhoto = PhotoCard(
                        id = "dup_battery_photo",
                        title = "Battery Photo (B&W)",
                        grayscale = true,
                        erasesInFront = false,
                        spawnTemplates = listOf(
                            PhotoSpawnTemplate(
                                MeshType.BATTERY, TexType.GRAYSCALE_STONE,
                                Vec3(0f, -0.55f, 0f), Vec3(0f, 0f, 0f), Vec3(0.65f, 0.9f, 0.65f),
                                floatArrayOf(0.95f, 0.95f, 0.95f, 1f),
                                solid = false, grayscale = true,
                                interactType = InteractType.PICKUP_BATTERY,
                                interactLabel = "Pick up Duplicate Battery",
                                isDuplicateBattery = true
                            )
                        ),
                        subtitleOnPlace = "Whoa! A second grayscale battery! Put both on the circuit pad."
                    )
                    showSubtitle("Captured the battery! Tap PLACE to duplicate it!", 3.6f)
                } else {
                    heldPhoto = target.photoPayload?.deepCopy()
                    showSubtitle("Photo captured! Tap PLACE to materialize it.", 3.4f)
                }
            }
            InteractType.PICKUP_BATTERY -> {
                if (heldBattery != null) {
                    showSubtitle("Already holding a battery!", 2.0f)
                    return
                }
                pushSnapshot()
                heldBattery = target.deepCopy()
                target.visible = false
                entities.remove(target)
                sound.playClick()
                showSubtitle("Holding battery. Bring it to a slot or drop & photograph it!", 3.2f)
            }
            InteractType.BATTERY_SLOT -> {
                val b = heldBattery
                if (b == null) {
                    showSubtitle("Bring a battery here first!", 2.2f)
                    return
                }
                if (target.slotOccupied) {
                    showSubtitle("This slot already has a battery.", 2.0f)
                    return
                }
                pushSnapshot()
                target.slotOccupied = true
                target.interactLabel = "Powered"
                b.pos = Vec3(target.pos.x, target.pos.y + 0.35f, target.pos.z)
                b.visible = true
                b.interactType = InteractType.NONE
                entities.add(b)
                heldBattery = null
                placedBatteries += 1
                sound.playBatteryHum()
                if (placedBatteries >= currentLevel.requiredBatteries) {
                    levelCleared = true
                    sound.playTeleport()
                    showSubtitle("Circuit powered! You beat all 6 puzzles!", 5.5f)
                } else {
                    showSubtitle("Slot powered ($placedBatteries / ${currentLevel.requiredBatteries})!", 3.0f)
                }
            }
            InteractType.CAT_NPC -> {
                sound.playCatPurr()
                showSubtitle("Be sure to catch my good side, alright?", 3.2f)
            }
            InteractType.TELEPORTER -> {
                sound.playTeleport()
                teleportFade = 1.0f
                val nextIdx = LevelId.entries.indexOf(currentLevel.id) + 1
                if (nextIdx < LevelId.entries.size) {
                    loadLevel(LevelId.entries[nextIdx])
                } else {
                    levelCleared = true
                    showSubtitle("All 6 Viewfinder puzzles completed!", 5.0f)
                }
            }
            InteractType.NONE -> Unit
        }
    }

    private fun triggerRewind() {
        val snap = rewind.pop() ?: run {
            showSubtitle("Nothing further to rewind.", 1.8f)
            return
        }
        player.pos = snap.playerPos
        player.yawDeg = snap.playerYaw
        player.pitchDeg = snap.playerPitch
        entities = snap.entities.toMutableList()
        puzzles = snap.puzzles.toMutableList()
        heldPhoto = snap.heldPhoto
        heldBattery = snap.heldBattery
        placedBatteries = snap.placedBatteries
        activeSubtitle = snap.subtitle
        rewindFlash = 1.0f
        sound.playRewind()
    }

    private fun findLookedEntity(): WorldEntity? {
        val origin = player.pos
        val dir = player.forwardVector()
        var closest: WorldEntity? = null
        var bestDist = 4.5f

        for (e in entities) {
            if (!e.visible || e.interactType == InteractType.NONE) continue
            val t = Math3D.rayVsBox(origin, dir, e.getAABB(), maxDist = bestDist)
            if (t != null && t < bestDist) {
                bestDist = t
                closest = e
            }
        }
        return closest
    }
}
