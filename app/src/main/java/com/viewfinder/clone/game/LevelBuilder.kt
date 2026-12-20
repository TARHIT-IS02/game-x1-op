package com.viewfinder.clone.game

data class LevelData(
    val id: LevelId,
    val spawnPos: Vec3,
    val spawnYaw: Float,
    val spawnPitch: Float,
    val objective: String,
    val introSubtitle: String?,
    val entities: MutableList<WorldEntity>,
    val puzzles: MutableList<AlignmentPuzzle>,
    val requiredBatteries: Int = 0,
    val skyTop: FloatArray = floatArrayOf(0.82f, 0.62f, 0.78f),
    val skyBottom: FloatArray = floatArrayOf(0.95f, 0.80f, 0.86f)
)

object LevelBuilder {

    fun build(level: LevelId): LevelData = when (level) {
        LevelId.OPEN_WORLD -> buildOpenWorld()
        LevelId.LEVEL_1_PAVILION -> buildLevel1()
        LevelId.LEVEL_2_BAMBOO -> buildLevel2()
        LevelId.LEVEL_3_TELEPORTER -> buildLevel3()
        LevelId.LEVEL_4_MOUNTAIN_PHOTO -> buildLevel4()
        LevelId.LEVEL_5_CAMERA_CAT -> buildLevel5()
        LevelId.LEVEL_6_BATTERIES -> buildLevel6()
    }


    private fun buildOpenWorld(): LevelData {
        val list = mutableListOf<WorldEntity>()
        val puzzles = mutableListOf<AlignmentPuzzle>()

        // Huge continuous terracotta floating courtyard connecting all 6 zones
        list.add(WorldEntity("ow_ground", MeshType.BOX, TexType.TERRACOTTA_TILE, Vec3(0f, -0.25f, -6f), scale = Vec3(58f, 0.5f, 52f), walkable = true, erasableByPhoto = false))
        // Walkways connecting zones
        list.add(WorldEntity("ow_path_n", MeshType.BOX, TexType.BRICK_PATH, Vec3(0f, 0.02f, -10f), scale = Vec3(4.0f, 0.06f, 22f), walkable = true, erasableByPhoto = false))
        list.add(WorldEntity("ow_path_e", MeshType.BOX, TexType.BRICK_PATH, Vec3(11f, 0.02f, -3f), scale = Vec3(18f, 0.06f, 3.6f), walkable = true, erasableByPhoto = false))
        list.add(WorldEntity("ow_path_w", MeshType.BOX, TexType.BRICK_PATH, Vec3(-11f, 0.02f, -3f), scale = Vec3(18f, 0.06f, 3.6f), walkable = true, erasableByPhoto = false))

        // ZONE 1: Wooden Slats & Tea House Pavilion (South-Center)
        val z1 = buildLevel1()
        for (e in z1.entities) if (e.id != "floor") list.add(e.copy(id = "z1_${e.id}", pos = e.pos + Vec3(0f, 0f, 8f)))
        for (p in z1.puzzles) puzzles.add(p.copy(id = "z1_${p.id}", targetPos = p.targetPos + Vec3(0f, 0f, 8f)))

        // ZONE 2: Bamboo Room & Blossom Tree (Center-North)
        val z2 = buildLevel2()
        for (e in z2.entities) if (e.id != "floor") list.add(e.copy(id = "z2_${e.id}", pos = e.pos + Vec3(0f, 0f, -10f)))
        for (p in z2.puzzles) puzzles.add(p.copy(id = "z2_${p.id}", targetPos = p.targetPos + Vec3(0f, 0f, -10f)))

        // ZONE 3: Elevated Teleporter (East Terrace)
        val z3 = buildLevel3()
        for (e in z3.entities) if (e.id != "floor") list.add(e.copy(id = "z3_${e.id}", pos = e.pos + Vec3(16f, 0f, -1f)))
        for (p in z3.puzzles) puzzles.add(p.copy(id = "z3_${p.id}", targetPos = p.targetPos + Vec3(16f, 0f, -1f)))

        // ZONE 4: B&W Mountain Photo Erase & Dual Alignment (West Garden)
        val z4 = buildLevel4()
        for (e in z4.entities) if (e.id != "floor") list.add(e.copy(id = "z4_${e.id}", pos = e.pos + Vec3(-16f, 0f, -1f)))
        for (p in z4.puzzles) puzzles.add(p.copy(id = "z4_${p.id}", targetPos = p.targetPos + Vec3(-16f, 0f, -1f)))

        // ZONE 5: Pedestal Camera, Stairs & Talking Cat (North-West)
        val z5 = buildLevel5()
        for (e in z5.entities) if (e.id != "floor") list.add(e.copy(id = "z5_${e.id}", pos = e.pos + Vec3(-15f, 0f, -18f)))

        // ZONE 6: Battery Duplication Puzzle (North-East)
        val z6 = buildLevel6()
        for (e in z6.entities) if (e.id != "main_floor") list.add(e.copy(id = "z6_${e.id}", pos = e.pos + Vec3(15f, 0f, -18f)))

        return LevelData(
            id = LevelId.OPEN_WORLD,
            spawnPos = Vec3(-1.0f, 1.65f, 13.0f),
            spawnYaw = 8f,
            spawnPitch = 2f,
            objective = "Explore all 6 connected puzzle zones — start by aligning the wooden slats!",
            introSubtitle = "Welcome to the Open World! Use the left joystick to walk and drag right to look.",
            entities = list,
            puzzles = puzzles,
            requiredBatteries = 2
        )
    }

    // ── Level 1: Wooden Slats & Tea House Pavilion (0:00-0:08) ────────────────
    private fun buildLevel1(): LevelData {
        val list = mutableListOf<WorldEntity>()
        // Floor courtyard
        list.add(WorldEntity("floor", MeshType.BOX, TexType.TERRACOTTA_TILE, Vec3(0f, -0.25f, 0f), scale = Vec3(18f, 0.5f, 18f), solid = true, walkable = true))
        // Blue decorative grass patches
        list.add(WorldEntity("grass_l", MeshType.BOX, TexType.GRASS_BLUE, Vec3(-3.2f, 0.12f, 1.5f), scale = Vec3(2.8f, 0.25f, 2.2f), solid = false))
        list.add(WorldEntity("grass_r", MeshType.BOX, TexType.GRASS_BLUE, Vec3(3.2f, 0.12f, 1.5f), scale = Vec3(2.6f, 0.25f, 2.2f), solid = false))

        // Angled warm wooden slat wall framing the pavilion
        list.add(WorldEntity("slat_left", MeshType.SLAT_WALL, TexType.WOOD_SLAT, Vec3(-2.6f, 2.6f, 0.5f), rot = Vec3(0f, 0f, 14f), scale = Vec3(3.6f, 6.2f, 0.45f), groupId = "slat_frame"))
        list.add(WorldEntity("slat_right", MeshType.SLAT_WALL, TexType.WOOD_SLAT, Vec3(2.6f, 2.6f, 0.5f), rot = Vec3(0f, 0f, -14f), scale = Vec3(3.6f, 6.2f, 0.45f), groupId = "slat_frame"))
        list.add(WorldEntity("sticky_note", MeshType.BOX, TexType.STICKY_NOTE, Vec3(-1.35f, 2.15f, 0.80f), rot = Vec3(0f, 0f, 5f), scale = Vec3(0.42f, 0.42f, 0.04f), solid = false, groupId = "slat_frame"))

        // Revealed Tea-House Pavilion (starts hidden, revealed when aligned!)
        list.add(WorldEntity("pav_base", MeshType.BOX, TexType.DARK_TEAL_WOOD, Vec3(0f, 0.25f, -3.5f), scale = Vec3(5.6f, 0.5f, 4.8f), solid = true, walkable = true, visible = false, groupId = "pavilion"))
        list.add(WorldEntity("pav_pillar_fl", MeshType.CYLINDER, TexType.DARK_TEAL_WOOD, Vec3(-2.2f, 2.0f, -1.6f), scale = Vec3(0.32f, 3.2f, 0.32f), visible = false, groupId = "pavilion"))
        list.add(WorldEntity("pav_pillar_fr", MeshType.CYLINDER, TexType.DARK_TEAL_WOOD, Vec3(2.2f, 2.0f, -1.6f), scale = Vec3(0.32f, 3.2f, 0.32f), visible = false, groupId = "pavilion"))
        list.add(WorldEntity("pav_pillar_bl", MeshType.CYLINDER, TexType.DARK_TEAL_WOOD, Vec3(-2.2f, 2.0f, -5.2f), scale = Vec3(0.32f, 3.2f, 0.32f), visible = false, groupId = "pavilion"))
        list.add(WorldEntity("pav_pillar_br", MeshType.CYLINDER, TexType.DARK_TEAL_WOOD, Vec3(2.2f, 2.0f, -5.2f), scale = Vec3(0.32f, 3.2f, 0.32f), visible = false, groupId = "pavilion"))
        list.add(WorldEntity("pav_back", MeshType.BOX, TexType.DARK_TEAL_WOOD, Vec3(0f, 2.0f, -5.5f), scale = Vec3(5.2f, 3.4f, 0.35f), visible = false, groupId = "pavilion"))
        list.add(WorldEntity("pav_roof", MeshType.ROOF_PYRAMID, TexType.DARK_TEAL_WOOD, Vec3(0f, 4.1f, -3.4f), scale = Vec3(6.8f, 1.8f, 6.2f), visible = false, groupId = "pavilion"))
        list.add(WorldEntity("pav_lawn", MeshType.BOX, TexType.GRASS_GREEN, Vec3(0f, 0.04f, -1.1f), scale = Vec3(4.8f, 0.12f, 1.5f), solid = false, visible = false, groupId = "pavilion"))
        list.add(WorldEntity("pav_tp", MeshType.TELEPORTER, TexType.CAMERA_ORANGE, Vec3(0f, 1.0f, -4.4f), scale = Vec3(1.1f, 2.0f, 0.9f), solid = false, visible = false, groupId = "pavilion", interactType = InteractType.TELEPORTER, interactLabel = "Enter Pavilion"))

        // Split preview silhouette visible through slats before alignment
        list.add(WorldEntity("pav_preview_l", MeshType.BOX, TexType.DARK_TEAL_WOOD, Vec3(-0.9f, 2.0f, -3.6f), scale = Vec3(1.8f, 2.6f, 0.2f), solid = false, groupId = "pav_preview"))
        list.add(WorldEntity("pav_preview_r", MeshType.BOX, TexType.DARK_TEAL_WOOD, Vec3(0.95f, 2.35f, -3.9f), scale = Vec3(1.8f, 2.6f, 0.2f), solid = false, groupId = "pav_preview"))
        list.add(WorldEntity("pav_preview_roof", MeshType.ROOF_PYRAMID, TexType.DARK_TEAL_WOOD, Vec3(0.05f, 3.45f, -3.75f), scale = Vec3(4.1f, 1.2f, 0.6f), solid = false, groupId = "pav_preview"))

        val puzzles = mutableListOf(
            AlignmentPuzzle(
                id = "align_pavilion",
                label = "Align the pavilion slats",
                targetPos = Vec3(0f, 1.65f, 4.4f),
                targetYaw = 0f,
                targetPitch = 2f,
                posTolerance = 2.2f,
                angleToleranceDeg = 22f,
                groupToReveal = "pavilion",
                groupToHide = "pav_preview",
                subtitleOnSolve = "Oh my... it spawned right in front of us!"
            )
        )

        return LevelData(
            id = LevelId.LEVEL_1_PAVILION,
            spawnPos = Vec3(-1.05f, 1.65f, 4.9f),
            spawnYaw = 11f,
            spawnPitch = 2f,
            objective = "Line up the wooden slats with the tea house and tap ALIGN",
            introSubtitle = "Wait... if we align where we're looking...",
            entities = list,
            puzzles = puzzles
        )
    }

    // ── Level 2: Bamboo Room & Purple Blossom Tree (0:08-0:24) ────────────────
    private fun buildLevel2(): LevelData {
        val list = mutableListOf<WorldEntity>()
        list.add(WorldEntity("floor", MeshType.BOX, TexType.BAMBOO, Vec3(0f, -0.25f, 2.8f), scale = Vec3(12f, 0.5f, 8f), walkable = true))
        list.add(WorldEntity("back_wall", MeshType.BOX, TexType.DARK_TEAL_WOOD, Vec3(0f, 2.2f, 6.6f), scale = Vec3(12f, 5f, 0.4f)))
        list.add(WorldEntity("roof", MeshType.BOX, TexType.DARK_TEAL_WOOD, Vec3(0f, 4.6f, 2.8f), scale = Vec3(12f, 0.4f, 8f)))

        // Vertical bamboo slats splitting the view
        val slatXs = listOf(-3.2f, -2.0f, -0.8f, 0.8f, 2.0f, 3.2f)
        slatXs.forEachIndexed { idx, x ->
            list.add(WorldEntity("bamboo_$idx", MeshType.CYLINDER, TexType.BAMBOO, Vec3(x, 2.2f, -0.6f), scale = Vec3(0.28f, 4.6f, 0.28f), groupId = "bamboo_slats"))
        }

        // Split tree + brick path preview
        list.add(WorldEntity("prev_path", MeshType.BOX, TexType.BRICK_PATH, Vec3(-0.35f, 0.2f, -4.4f), scale = Vec3(2.0f, 0.4f, 5.2f), solid = false, groupId = "tree_preview"))
        list.add(WorldEntity("prev_trunk", MeshType.CYLINDER, TexType.DARK_TEAL_WOOD, Vec3(0.3f, 1.5f, -6.4f), scale = Vec3(0.45f, 2.6f, 0.45f), solid = false, groupId = "tree_preview"))
        list.add(WorldEntity("prev_canopy", MeshType.TREE_CANOPY, TexType.BLOSSOM_PURPLE, Vec3(0.3f, 3.2f, -6.4f), scale = Vec3(3.1f, 2.3f, 3.1f), solid = false, groupId = "tree_preview"))

        // Solid revealed brick bridge & purple blossom tree
        list.add(WorldEntity("bridge", MeshType.BOX, TexType.BRICK_PATH, Vec3(0f, -0.15f, -4.8f), scale = Vec3(2.8f, 0.4f, 8.2f), walkable = true, visible = false, groupId = "tree_path"))
        list.add(WorldEntity("grass_edge_l", MeshType.BOX, TexType.GRASS_GREEN, Vec3(-1.3f, 0.1f, -5.0f), scale = Vec3(0.7f, 0.25f, 7.6f), solid = false, visible = false, groupId = "tree_path"))
        list.add(WorldEntity("grass_edge_r", MeshType.BOX, TexType.GRASS_GREEN, Vec3(1.3f, 0.1f, -5.0f), scale = Vec3(0.7f, 0.25f, 7.6f), solid = false, visible = false, groupId = "tree_path"))
        list.add(WorldEntity("tree_trunk", MeshType.CYLINDER, TexType.DARK_TEAL_WOOD, Vec3(0f, 1.5f, -7.8f), scale = Vec3(0.55f, 3.2f, 0.55f), visible = false, groupId = "tree_path"))
        list.add(WorldEntity("tree_canopy", MeshType.TREE_CANOPY, TexType.BLOSSOM_PURPLE, Vec3(0f, 3.6f, -7.8f), scale = Vec3(3.8f, 2.8f, 3.8f), visible = false, groupId = "tree_path"))
        list.add(WorldEntity("tp_end", MeshType.TELEPORTER, TexType.CAMERA_ORANGE, Vec3(0f, 1.0f, -6.6f), scale = Vec3(1.1f, 2.0f, 0.9f), solid = false, visible = false, groupId = "tree_path", interactType = InteractType.TELEPORTER, interactLabel = "Teleport Next"))

        val puzzles = mutableListOf(
            AlignmentPuzzle(
                id = "align_tree",
                label = "Align the bamboo view",
                targetPos = Vec3(0f, 1.65f, 3.4f),
                targetYaw = 0f,
                targetPitch = 3f,
                posTolerance = 2.0f,
                angleToleranceDeg = 20f,
                groupToReveal = "tree_path",
                groupToHide = "tree_preview",
                subtitleOnSolve = "Nice one! Sorry, the simulation is really buggy on my end."
            )
        )

        return LevelData(
            id = LevelId.LEVEL_2_BAMBOO,
            spawnPos = Vec3(1.2f, 1.65f, 4.0f),
            spawnYaw = -16f,
            spawnPitch = 2f,
            objective = "Align the vertical bamboo slats to materialize the blossom tree path",
            introSubtitle = "Line up the walkway through the bamboo slats.",
            entities = list,
            puzzles = puzzles
        )
    }

    // ── Level 3: Elevated Teleporter Alignment (0:24-0:39) ────────────────────
    private fun buildLevel3(): LevelData {
        val list = mutableListOf<WorldEntity>()
        list.add(WorldEntity("floor", MeshType.BOX, TexType.TERRACOTTA_TILE, Vec3(0f, -0.25f, 0f), scale = Vec3(18f, 0.5f, 18f), walkable = true))
        list.add(WorldEntity("wall_l", MeshType.BOX, TexType.PINK_PLASTER, Vec3(-5.2f, 2.5f, -1.5f), scale = Vec3(1.2f, 5.2f, 9f)))
        list.add(WorldEntity("stairs_up", MeshType.STAIRS, TexType.PINK_PLASTER, Vec3(-3.2f, 0.9f, 2.0f), rot = Vec3(0f, 0f, 0f), scale = Vec3(2.4f, 1.8f, 4.2f), walkable = true))
        list.add(WorldEntity("upper_deck", MeshType.BOX, TexType.PINK_PLASTER, Vec3(-3.2f, 1.65f, -1.6f), scale = Vec3(3.0f, 0.3f, 3.0f), walkable = true))
        list.add(WorldEntity("wall_cut", MeshType.BOX, TexType.PINK_PLASTER, Vec3(2.6f, 1.8f, -2.2f), scale = Vec3(2.2f, 3.8f, 0.4f)))

        // Split teleporter preview visible before climbing stairs
        list.add(WorldEntity("tp_frag_1", MeshType.BOX, TexType.CAMERA_ORANGE, Vec3(0.4f, 0.8f, -4.4f), scale = Vec3(0.75f, 1.4f, 0.45f), solid = false, groupId = "tp_preview"))
        list.add(WorldEntity("tp_frag_2", MeshType.BOX, TexType.CAMERA_ORANGE, Vec3(1.3f, 1.7f, -4.8f), scale = Vec3(0.75f, 1.4f, 0.45f), solid = false, groupId = "tp_preview"))

        // Solid revealed teleporter
        list.add(WorldEntity("tp_floor", MeshType.BOX, TexType.BRICK_PATH, Vec3(0.8f, 0.08f, -4.2f), scale = Vec3(3.0f, 0.16f, 3.0f), walkable = true, visible = false, groupId = "tp_solid"))
        list.add(WorldEntity("tp_real", MeshType.TELEPORTER, TexType.CAMERA_ORANGE, Vec3(0.8f, 1.0f, -4.6f), scale = Vec3(1.2f, 2.0f, 1.0f), solid = false, visible = false, groupId = "tp_solid", interactType = InteractType.TELEPORTER, interactLabel = "Teleport"))

        val puzzles = mutableListOf(
            AlignmentPuzzle(
                id = "align_tp_high",
                label = "Align teleporter from above",
                targetPos = Vec3(-3.0f, 3.45f, -1.6f),
                targetYaw = 50f,
                targetPitch = -18f,
                posTolerance = 2.4f,
                angleToleranceDeg = 28f,
                groupToReveal = "tp_solid",
                groupToHide = "tp_preview",
                subtitleOnSolve = "There we go! We summoned it in — step onto it to teleport!"
            )
        )

        return LevelData(
            id = LevelId.LEVEL_3_TELEPORTER,
            spawnPos = Vec3(0.4f, 1.65f, 3.6f),
            spawnYaw = 8f,
            spawnPitch = -2f,
            objective = "Climb the stairs on the left to get a higher angle and align the teleporter",
            introSubtitle = "It's almost like I need to be higher...",
            entities = list,
            puzzles = puzzles
        )
    }

    // ── Level 4: Mountain Photo Erase, Rewind & Dual Alignment (0:40-1:24) ────
    private fun buildLevel4(): LevelData {
        val list = mutableListOf<WorldEntity>()
        list.add(WorldEntity("floor", MeshType.BOX, TexType.TERRACOTTA_TILE, Vec3(0f, -0.25f, 0f), scale = Vec3(22f, 0.5f, 22f), walkable = true))

        // Table + Mountain B&W Photo pickup
        list.add(WorldEntity("table", MeshType.BOX, TexType.PINK_PLASTER, Vec3(-2.1f, 0.5f, 4.2f), scale = Vec3(1.8f, 1.0f, 1.1f), erasableByPhoto = false))
        val mtnCard = PhotoCard(
            id = "mountain_bw",
            title = "Mountain Photo (B&W)",
            grayscale = true,
            erasesInFront = true,
            eraseRadius = 4.0f,
            isMountainErase = true,
            subtitleOnPlace = "Path cleared! Now align the tree, then the teleporter. Use REW if needed!"
        )
        list.add(WorldEntity(
            "pickup_mtn_photo", MeshType.PLANE, TexType.MOUNTAIN_BW, Vec3(-2.1f, 1.06f, 4.2f),
            rot = Vec3(-90f, 0f, 0f), scale = Vec3(0.85f, 0.85f, 0.1f),
            solid = false, grayscale = true, erasableByPhoto = false,
            interactType = InteractType.PICKUP_PHOTO, interactLabel = "Pick up photo",
            photoPayload = mtnCard
        ))

        // Fence and blocking pink wall (erasable by mountain photo!)
        list.add(WorldEntity("block_fence_l", MeshType.FENCE_PANEL, TexType.DARK_TEAL_WOOD, Vec3(-1.4f, 1.4f, 1.2f), scale = Vec3(2.8f, 2.8f, 0.25f), erasableByPhoto = true))
        list.add(WorldEntity("block_fence_r", MeshType.FENCE_PANEL, TexType.DARK_TEAL_WOOD, Vec3(1.6f, 1.4f, 1.2f), scale = Vec3(3.0f, 2.8f, 0.25f), erasableByPhoto = true))
        list.add(WorldEntity("block_wall_side", MeshType.BOX, TexType.PINK_PLASTER, Vec3(0.8f, 1.8f, -1.8f), scale = Vec3(2.2f, 3.6f, 0.45f), erasableByPhoto = true))

        // Dual alignment targets behind fence
        list.add(WorldEntity("l4_tree_prev", MeshType.TREE_CANOPY, TexType.BLOSSOM_PURPLE, Vec3(-1.6f, 2.6f, -3.4f), scale = Vec3(2.2f, 2.0f, 0.5f), solid = false, groupId = "l4_tree_prev"))
        list.add(WorldEntity("l4_tree_real", MeshType.TREE_CANOPY, TexType.BLOSSOM_PURPLE, Vec3(-2.0f, 3.2f, -4.0f), scale = Vec3(3.0f, 2.6f, 3.0f), visible = false, groupId = "l4_tree_real"))
        list.add(WorldEntity("l4_tree_trunk", MeshType.CYLINDER, TexType.DARK_TEAL_WOOD, Vec3(-2.0f, 1.4f, -4.0f), scale = Vec3(0.45f, 2.8f, 0.45f), visible = false, groupId = "l4_tree_real"))
        list.add(WorldEntity("l4_path", MeshType.BOX, TexType.BRICK_PATH, Vec3(-1.6f, 0.08f, -3.8f), scale = Vec3(3.2f, 0.16f, 4.6f), walkable = true, visible = false, groupId = "l4_tree_real"))

        list.add(WorldEntity("l4_tp_prev", MeshType.BOX, TexType.CAMERA_ORANGE, Vec3(2.2f, 1.2f, -4.8f), scale = Vec3(1.1f, 1.8f, 0.4f), solid = false, groupId = "l4_tp_prev"))
        list.add(WorldEntity("l4_tp_real", MeshType.TELEPORTER, TexType.CAMERA_ORANGE, Vec3(2.2f, 1.0f, -5.2f), scale = Vec3(1.2f, 2.0f, 1.0f), solid = false, visible = false, groupId = "l4_tp_real", interactType = InteractType.TELEPORTER, interactLabel = "Teleport"))

        val puzzles = mutableListOf(
            AlignmentPuzzle(
                id = "l4_align_tree",
                label = "Align garden tree",
                targetPos = Vec3(-1.4f, 1.65f, -0.5f),
                targetYaw = 0f,
                targetPitch = 4f,
                posTolerance = 2.4f,
                angleToleranceDeg = 25f,
                groupToReveal = "l4_tree_real",
                groupToHide = "l4_tree_prev",
                subtitleOnSolve = "Tree aligned! Now line up the teleporter behind the wall."
            ),
            AlignmentPuzzle(
                id = "l4_align_tp",
                label = "Align teleporter",
                targetPos = Vec3(1.8f, 1.65f, -1.2f),
                targetYaw = 0f,
                targetPitch = 0f,
                posTolerance = 2.5f,
                angleToleranceDeg = 25f,
                groupToReveal = "l4_tp_real",
                groupToHide = "l4_tp_prev",
                subtitleOnSolve = "Both aligned! Step onto the teleporter."
            )
        )

        return LevelData(
            id = LevelId.LEVEL_4_MOUNTAIN_PHOTO,
            spawnPos = Vec3(-0.5f, 1.65f, 5.4f),
            spawnYaw = -12f,
            spawnPitch = -5f,
            objective = "Pick up the B&W mountain photo, erase the fence & wall, and align the two cutouts",
            introSubtitle = "Pick up the mountain photo from the table!",
            entities = list,
            puzzles = puzzles
        )
    }

    // ── Level 5: Pedestal Camera, Stairs & Talking Cat (1:25-1:46) ────────────
    private fun buildLevel5(): LevelData {
        val list = mutableListOf<WorldEntity>()
        list.add(WorldEntity("floor", MeshType.BOX, TexType.TERRACOTTA_TILE, Vec3(0f, -0.25f, 2f), scale = Vec3(18f, 0.5f, 14f), walkable = true))
        list.add(WorldEntity("upper_ledge", MeshType.BOX, TexType.PINK_PLASTER, Vec3(0f, 1.5f, -5.2f), scale = Vec3(12f, 3.0f, 5.5f), walkable = true))
        list.add(WorldEntity("side_stairs", MeshType.STAIRS, TexType.PINK_PLASTER, Vec3(-4.2f, 1.4f, 0.4f), scale = Vec3(2.4f, 2.8f, 4.2f), walkable = true))

        // First pedestal camera photographs the stairs
        val stairsCard = PhotoCard(
            id = "captured_stairs",
            title = "Stairs Photo (B&W)",
            grayscale = true,
            erasesInFront = false,
            spawnTemplates = listOf(
                PhotoSpawnTemplate(
                    MeshType.STAIRS, TexType.GRAYSCALE_STONE,
                    Vec3(0f, -0.2f, 0f), Vec3(0f, 0f, 0f), Vec3(2.8f, 3.0f, 4.6f),
                    floatArrayOf(0.9f, 0.9f, 0.9f, 1f), solid = true, walkable = true, grayscale = true
                )
            ),
            subtitleOnPlace = "Stairs placed! Climb up to the second orange camera."
        )
        list.add(WorldEntity(
            "cam_1", MeshType.PEDESTAL_CAMERA, TexType.CAMERA_ORANGE, Vec3(1.8f, 0.9f, 2.6f),
            rot = Vec3(0f, -35f, 0f), scale = Vec3(0.75f, 1.8f, 0.75f),
            interactType = InteractType.PEDESTAL_CAMERA, interactLabel = "Use Camera (2 shots)",
            shotCount = 2, photoPayload = stairsCard, erasableByPhoto = false
        ))

        // Striped cat sitting on ledge above second camera
        list.add(WorldEntity(
            "cat_npc", MeshType.CAT, TexType.CAT_STRIPED, Vec3(1.4f, 4.4f, -6.2f),
            scale = Vec3(0.85f, 0.7f, 1.0f), solid = false,
            interactType = InteractType.CAT_NPC, interactLabel = "Pet Cat"
        ))

        // Second pedestal camera photographs teleporter + cat
        val tpCatCard = PhotoCard(
            id = "captured_tp_cat",
            title = "Teleporter & Cat",
            grayscale = true,
            erasesInFront = false,
            spawnTemplates = listOf(
                PhotoSpawnTemplate(
                    MeshType.TELEPORTER, TexType.GRAYSCALE_STONE,
                    Vec3(0f, 0.0f, 0f), Vec3(0f, 0f, 0f), Vec3(1.2f, 2.0f, 1.0f),
                    floatArrayOf(0.92f, 0.92f, 0.92f, 1f), solid = false, grayscale = true,
                    interactType = InteractType.TELEPORTER, interactLabel = "Teleport Out"
                ),
                PhotoSpawnTemplate(
                    MeshType.CAT, TexType.CAT_STRIPED,
                    Vec3(-1.3f, -0.5f, 0.4f), Vec3(0f, 25f, 0f), Vec3(0.85f, 0.7f, 1.0f),
                    floatArrayOf(0.95f, 0.95f, 0.95f, 1f), solid = false, grayscale = true,
                    interactType = InteractType.CAT_NPC, interactLabel = "Pet Cat"
                )
            ),
            subtitleOnPlace = "Excellent shot! Step on the teleporter."
        )
        list.add(WorldEntity(
            "cam_2", MeshType.PEDESTAL_CAMERA, TexType.CAMERA_ORANGE, Vec3(0.5f, 3.9f, -4.4f),
            rot = Vec3(0f, 0f, 0f), scale = Vec3(0.75f, 1.8f, 0.75f),
            interactType = InteractType.PEDESTAL_CAMERA, interactLabel = "Use Camera (2 shots)",
            shotCount = 2, photoPayload = tpCatCard, erasableByPhoto = false
        ))

        return LevelData(
            id = LevelId.LEVEL_5_CAMERA_CAT,
            spawnPos = Vec3(1.8f, 1.65f, 5.2f),
            spawnYaw = 0f,
            spawnPitch = -2f,
            objective = "Photograph the stairs with Camera 1, place them, then photograph the cat & teleporter",
            introSubtitle = "Use the orange pedestal camera to capture the stairs!",
            entities = list,
            puzzles = mutableListOf()
        )
    }

    // ── Level 6: Battery Duplication Puzzle (1:47-2:25) ───────────────────────
    private fun buildLevel6(): LevelData {
        val list = mutableListOf<WorldEntity>()
        // Main platform
        list.add(WorldEntity("main_floor", MeshType.BOX, TexType.TERRACOTTA_TILE, Vec3(0f, -0.25f, 2.2f), scale = Vec3(14f, 0.5f, 8.5f), walkable = true))
        // Far platform across the gap
        list.add(WorldEntity("far_floor", MeshType.BOX, TexType.PINK_PLASTER, Vec3(0f, -0.25f, -7.2f), scale = Vec3(10f, 0.5f, 5.5f), walkable = true))
        // Decorative vine wall ledge on the left
        list.add(WorldEntity("vine_ledge", MeshType.BOX, TexType.PINK_PLASTER, Vec3(-5.2f, 0.6f, -2.5f), scale = Vec3(3.2f, 1.2f, 5.0f), walkable = true))
        list.add(WorldEntity("vines", MeshType.BOX, TexType.GRASS_BLUE, Vec3(-3.55f, 0.6f, -2.5f), scale = Vec3(0.25f, 1.3f, 4.6f), solid = false))

        // Circuit pad + two battery slots
        list.add(WorldEntity("circuit_pad", MeshType.CIRCUIT_PAD, TexType.CIRCUIT_PAD, Vec3(2.8f, 0.04f, 2.6f), scale = Vec3(3.6f, 0.12f, 2.8f), walkable = true, erasableByPhoto = false))
        list.add(WorldEntity("slot_1", MeshType.BOX, TexType.CAMERA_ORANGE, Vec3(1.8f, 0.35f, 2.6f), scale = Vec3(0.7f, 0.7f, 0.7f), solid = false, erasableByPhoto = false, interactType = InteractType.BATTERY_SLOT, interactLabel = "Place Battery (Slot 1)"))
        list.add(WorldEntity("slot_2", MeshType.BOX, TexType.CAMERA_ORANGE, Vec3(3.8f, 0.35f, 2.6f), scale = Vec3(0.7f, 0.7f, 0.7f), solid = false, erasableByPhoto = false, interactType = InteractType.BATTERY_SLOT, interactLabel = "Place Battery (Slot 2)"))

        // Only 1 real red battery on the far platform
        list.add(WorldEntity(
            "battery_orig", MeshType.BATTERY, TexType.BATTERY_RED, Vec3(0f, 0.55f, -7.2f),
            scale = Vec3(0.65f, 0.9f, 0.65f), solid = false, erasableByPhoto = false,
            interactType = InteractType.PICKUP_BATTERY, interactLabel = "Pick up Battery"
        ))

        // Pedestal Camera (5 shots): builds bridge, then duplicates battery when battery is held/nearby
        val bridgeCard = PhotoCard(
            id = "bridge_photo",
            title = "Vine Bridge (B&W)",
            grayscale = true,
            erasesInFront = false,
            spawnTemplates = listOf(
                PhotoSpawnTemplate(
                    MeshType.BOX, TexType.GRAYSCALE_STONE,
                    Vec3(0f, -1.6f, 0f), Vec3(0f, 0f, 0f), Vec3(3.6f, 0.4f, 6.2f),
                    floatArrayOf(0.92f, 0.92f, 0.92f, 1f), solid = true, walkable = true, grayscale = true
                )
            ),
            subtitleOnPlace = "Bridge built! Cross over to grab the red battery."
        )
        list.add(WorldEntity(
            "cam_bridge", MeshType.PEDESTAL_CAMERA, TexType.CAMERA_ORANGE, Vec3(-2.6f, 0.9f, -0.6f),
            rot = Vec3(0f, 18f, 0f), scale = Vec3(0.75f, 1.8f, 0.75f),
            interactType = InteractType.PEDESTAL_CAMERA, interactLabel = "Use Camera (5 shots)",
            shotCount = 5, photoPayload = bridgeCard, erasableByPhoto = false
        ))

        return LevelData(
            id = LevelId.LEVEL_6_BATTERIES,
            spawnPos = Vec3(0f, 1.65f, 4.8f),
            spawnYaw = 0f,
            spawnPitch = -4f,
            objective = "Build a bridge, grab the battery, photograph it to duplicate, and fill both slots!",
            introSubtitle = "We need 2 batteries, but there's only 1... time to duplicate it with the camera!",
            entities = list,
            puzzles = mutableListOf(),
            requiredBatteries = 2
        )
    }
}
