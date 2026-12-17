# Spatial Photo Studio (Android)

Minimalist, GPU-accelerated 3D-space photo editing studio built with Kotlin, Jetpack Compose, Material 3, and OpenGL ES 3.0.

## Key Features
- **3D Spatial Artboard & 2D Sync**: Edit 2D photos on a floating artboard inside an interactive 3D viewport (orbit, pan, pinch-zoom), or switch seamlessly to pixel-accurate **2D** preview and **Split** before/after wipe compare.
- **Full GPU Shader Pipeline (OpenGL ES 3.0)**: Exposure, brightness, contrast, highlights, shadows, whites, blacks, gamma, temperature, tint, saturation, vibrance, hue shift, split toning, monochrome mix, sharpen, clarity, dehaze, film grain, chromatic aberration, vignette, rotation, flip, and crop zoom all execute on the GPU for 120fps responsiveness.
- **3D Studio Relighting Rig**: Real-time Blinn-Phong directional lighting over a GPU luminance-derived normal map with adjustable azimuth, elevation, intensity, relief depth, and specularity.
- **Multi-Plane Z-Depth Layers**: Adjustable spatial elevation, plane Z-spacing, camera FOV, reference floor grid, and artboard border.
- **Original-Quality Offscreen GPU Export**: EGL ES 3.0 pbuffer exporter renders full-resolution outputs in PNG (lossless), JPEG, WebP (lossless), and WebP (compact) straight to `Pictures/SpatialPhotoStudio`.
- **Minimalist Dark Gray Boxy UI**: Neutral dark gray and dark light-gray palette, 2–6dp boxy geometry, tabular monospace numerals, and vector icons only (no neon accents, no emojis).
- **Manual Studio Settings**: Hide/unhide tools, reorder tool dock positions, toggle 120fps preferred display mode, telemetry HUD, 3D reference grid, artboard frame, and haptics.

## Project Structure
- `core/model/`: Immutable state models (`AdjustmentState`, `EditorTool`, `SpatialCameraState`, `ExportConfig`, `AppSettings`).
- `core/math/`: Pure Kotlin 4x4 column-major matrix & spherical vector math (`Matrix3D`).
- `core/history/`: Fixed-capacity snapshot Undo/Redo stack (`HistoryManager`).
- `core/data/`: SharedPreferences JSON persistence (`SettingsRepository`).
- `engine/gpu/`: GLSL ES 3.0 shaders (`ShaderLibrary`), texture utils (`GLTextureUtils`), live renderer (`SpatialSceneRenderer`), and full-res offscreen exporter (`OffscreenGpuExporter`).
- `engine/io/`: EXIF-safe multi-format image import and MediaStore export (`ImageIOManager`).
- `ui/`: Theme, ViewModel, boxy components, EditorScreen, SettingsScreen.
- `src/test/`: JVM unit tests for math, state clamping, undo/redo history, and tool ordering.

## Build & Run
1. Open the `SpatialPhotoStudio` folder in **Android Studio Ladybug (2024.2+)** or newer.
2. Let Gradle sync (AGP 8.7.3, Kotlin 2.0.21, compileSdk 35, minSdk 26).
3. Run unit tests: `./gradlew testDebugUnitTest` (or via Android Studio Test Runner).
4. Build debug APK: `./gradlew assembleDebug` (or click **Run** on an OpenGL ES 3.0 capable Android device/emulator).
