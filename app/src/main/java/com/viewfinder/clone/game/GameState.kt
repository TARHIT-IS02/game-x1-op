package com.viewfinder.clone.game

enum class MeshType {
    BOX,
    PLANE,
    CYLINDER,
    ROOF_PYRAMID,
    STAIRS,
    TREE_CANOPY,
    CAT,
    TELEPORTER,
    PEDESTAL_CAMERA,
    BATTERY,
    CIRCUIT_PAD,
    SLAT_WALL,
    FENCE_PANEL
}

enum class TexType {
    TERRACOTTA_TILE,
    PINK_PLASTER,
    WOOD_SLAT,
    BAMBOO,
    BRICK_PATH,
    GRASS_GREEN,
    GRASS_BLUE,
    DARK_TEAL_WOOD,
    BLOSSOM_PURPLE,
    MOUNTAIN_BW,
    STICKY_NOTE,
    CIRCUIT_PAD,
    CAMERA_ORANGE,
    BATTERY_RED,
    CAT_STRIPED,
    GRAYSCALE_STONE
}

enum class LevelId(val number: Int, val title: String) {
    OPEN_WORLD(0, "Open World (All 6 Zones)"),
    LEVEL_1_PAVILION(1, "Wooden Slats & Pavilion"),
    LEVEL_2_BAMBOO(2, "Bamboo Room & Blossom Tree"),
    LEVEL_3_TELEPORTER(3, "Elevated Teleporter"),
    LEVEL_4_MOUNTAIN_PHOTO(4, "Mountain Photo & Rewind"),
    LEVEL_5_CAMERA_CAT(5, "Pedestal Camera & Cat"),
    LEVEL_6_BATTERIES(6, "Battery Duplication")
}

data class HudSnapshot(
    val levelNumber: Int = 0,
    val levelTitle: String = "",
    val objective: String = "",
    val interactPrompt: String? = null,
    val canAlign: Boolean = false,
    val alignProgress: Float = 0f,
    val holdingPhotoTitle: String? = null,
    val holdingPhotoGrayscale: Boolean = false,
    val holdingPhotoRollDeg: Float = 0f,
    val holdingBattery: Boolean = false,
    val cameraShotsLeft: Int? = null,
    val batteryCountText: String? = null,
    val subtitle: String? = null,
    val rewinding: Boolean = false,
    val rewindFlash: Float = 0f,
    val shutterFlash: Float = 0f,
    val teleportFade: Float = 0f,
    val levelCleared: Boolean = false,
    val rewindStackSize: Int = 0,
    val fps: Int = 120,
    val rainEnabled: Boolean = false,
    val joyX: Float = 0f,
    val joyY: Float = 0f,
    val joyActive: Boolean = false
)
