package com.viewfinder.clone.game

data class PhotoSpawnTemplate(
    val meshType: MeshType,
    val texType: TexType,
    val localOffset: Vec3,
    val rot: Vec3,
    val scale: Vec3,
    val tint: FloatArray,
    val solid: Boolean = true,
    val walkable: Boolean = false,
    val grayscale: Boolean = true,
    val interactType: InteractType = InteractType.NONE,
    val interactLabel: String? = null,
    val isDuplicateBattery: Boolean = false,
    val tag: String = "photo_spawn"
) {
    fun deepCopy(): PhotoSpawnTemplate = copy(
        localOffset = localOffset.copyVec(),
        rot = rot.copyVec(),
        scale = scale.copyVec(),
        tint = tint.copyOf()
    )
}

data class PhotoCard(
    val id: String,
    val title: String,
    val grayscale: Boolean = true,
    val erasesInFront: Boolean = true,
    val eraseRadius: Float = 4.2f,
    val spawnTemplates: List<PhotoSpawnTemplate> = emptyList(),
    var rollDeg: Float = 0f,
    val isMountainErase: Boolean = false,
    val subtitleOnPlace: String? = null
) {
    fun deepCopy(): PhotoCard = copy(
        spawnTemplates = spawnTemplates.map { it.deepCopy() }
    )
}
