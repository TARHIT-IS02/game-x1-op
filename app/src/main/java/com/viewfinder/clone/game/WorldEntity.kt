package com.viewfinder.clone.game

data class WorldEntity(
    val id: String,
    val meshType: MeshType,
    val texType: TexType,
    var pos: Vec3,
    var rot: Vec3 = Vec3(0f, 0f, 0f), // x=pitch, y=yaw, z=roll in degrees
    var scale: Vec3 = Vec3(1f, 1f, 1f),
    var colorTint: FloatArray = floatArrayOf(1f, 1f, 1f, 1f),
    var solid: Boolean = true,
    var walkable: Boolean = false,
    var visible: Boolean = true,
    var grayscale: Boolean = false,
    var erasableByPhoto: Boolean = true,
    var groupId: String? = null,
    var interactLabel: String? = null,
    var interactType: InteractType = InteractType.NONE,
    var shotCount: Int = 0,
    var targetCameraId: String? = null,
    var photoPayload: PhotoCard? = null,
    var isDuplicateBattery: Boolean = false,
    var slotOccupied: Boolean = false
) {
    fun getAABB(): AABB {
        val hx = kotlin.math.abs(scale.x) * 0.5f
        val hy = kotlin.math.abs(scale.y) * 0.5f
        val hz = kotlin.math.abs(scale.z) * 0.5f
        return AABB(
            pos.x - hx, pos.y - hy, pos.z - hz,
            pos.x + hx, pos.y + hy, pos.z + hz
        )
    }

    fun deepCopy(): WorldEntity = copy(
        pos = pos.copyVec(),
        rot = rot.copyVec(),
        scale = scale.copyVec(),
        colorTint = colorTint.copyOf(),
        photoPayload = photoPayload?.deepCopy()
    )
}

enum class InteractType {
    NONE,
    TELEPORTER,
    PICKUP_PHOTO,
    PEDESTAL_CAMERA,
    PICKUP_BATTERY,
    BATTERY_SLOT,
    CAT_NPC
}

data class AlignmentPuzzle(
    val id: String,
    val label: String,
    val targetPos: Vec3,
    val targetYaw: Float,
    val targetPitch: Float,
    val posTolerance: Float = 1.65f,
    val angleToleranceDeg: Float = 19f,
    val groupToReveal: String,
    val groupToHide: String? = null,
    val unalignedSliceOffset: Float = 0.85f,
    var solved: Boolean = false,
    var requiresGroupSolved: String? = null,
    var subtitleOnSolve: String? = null
) {
    fun deepCopy(): AlignmentPuzzle = copy(targetPos = targetPos.copyVec())
}
