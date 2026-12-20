# Perspective Frame (Android OpenGL ES 3.0 Puzzle Game)

A native Android Studio Kotlin + OpenGL ES 3.0 first-person perspective puzzle game recreating the six mechanics and sequences from the reference video:

1. **Level 1 — Wooden Slats & Tea House Pavilion**: Align your camera angle to snap the slatted tea house cutout into 3D reality.
2. **Level 2 — Bamboo Room & Blossom Tree Path**: Inside the pavilion, align the vertical bamboo slats to materialize the brick walkway and purple blossom tree.
3. **Level 3 — Elevated Teleporter Alignment**: Climb the pink stairs to find the higher angle that reassembles the fragmented teleporter, then step on and teleport.
4. **Level 4 — Mountain Photo Erase & Dual Alignment**: Pick up the B&W mountain photo, place/rotate it to erase the wall and fence, walk through to align the tree path and teleporter, and use **Rewind** (with VHS effect) whenever you need to reposition.
5. **Level 5 — Pedestal Camera, Stairs & Talking Cat**: Photograph the staircase with the orange pedestal camera (`2` shots), place it in grayscale to climb up, photograph the teleporter and striped cat, spawn them, and teleport out.
6. **Level 6 — Battery Duplication Puzzle**: Use the pedestal camera (`5` shots) to bridge the gap with the vine-covered ledge, carry the red battery onto the bridge, photograph it to duplicate a second grayscale battery, and power both circuit pad slots.

## Build & Run in Android Studio

1. Extract this ZIP archive.
2. Open **Android Studio** (Koala / Ladybug or newer, JDK 17).
3. Choose **File → Open...** and select the `ViewfinderAndroid` folder.
4. Let Gradle sync (downloads AndroidX AppCompat & Material automatically).
5. Run on an Android device or emulator (API 24+, OpenGL ES 3.0), or build the APK via **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Controls (Touch)

- **Left half drag**: Virtual thumbstick (move forward, backward, strafe).
- **Right half drag**: First-person camera look.
- **ALIGN / PLACE**: Snap aligned cutout OR place held photo into the 3D world.
- **E / USE**: Pick up photo, operate pedestal camera, pick up/drop battery, or activate teleporter.
- **ROT**: Rotate held photo (left/right angle) before placing.
- **REW**: Hold/tap to rewind recent actions with VHS scanline effect.
- **JUMP**: Jump onto low ledges or stairs.
- **Top-right Level Pill**: Jump directly to any of the 6 levels.
