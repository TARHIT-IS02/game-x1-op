package com.viewfinder.clone.game

data class WorldSnapshot(
    val playerPos: Vec3,
    val playerYaw: Float,
    val playerPitch: Float,
    val entities: List<WorldEntity>,
    val puzzles: List<AlignmentPuzzle>,
    val heldPhoto: PhotoCard?,
    val heldBattery: WorldEntity?,
    val placedBatteries: Int,
    val subtitle: String?
)

class RewindSystem(private val maxSnapshots: Int = 24) {
    private val stack = ArrayDeque<WorldSnapshot>()

    fun clear() = stack.clear()

    fun size(): Int = stack.size

    fun push(snapshot: WorldSnapshot) {
        if (stack.size >= maxSnapshots) stack.removeFirst()
        stack.addLast(snapshot)
    }

    fun pop(): WorldSnapshot? = if (stack.isNotEmpty()) stack.removeLast() else null
}
