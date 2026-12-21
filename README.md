# Regen Timer 1.0.0 for Minecraft 26.3 (Fabric)

Shows the exact tick/second your next natural health regeneration will occur based on your current food level and saturation, along with a configurable on-screen health display.

### In-Game HUD
<img src="screenshots/6b3165832df594ea023ac9982ee2ec67eb7408e6.png" alt="In-Game HUD" width="100%">

### Regen Timer Settings
<img src="screenshots/69c097c1bb1266bc10355e44006e3564abdeb64c.png" alt="Regen Timer Settings" width="100%">

### Health Display Settings
<img src="screenshots/f3fbba60677a60f7317e96692f3c31f67d8a4d30.png" alt="Health Display Settings" width="100%">

## Install
1. Download `regentimer-1.0.0+26.3.jar` from the **Releases** page.
2. Place the `.jar` file in your `.minecraft/mods` folder.

## Requires
- Minecraft 26.3 (Java Edition)
- Fabric Loader 0.19.5 or newer
- Fabric API for 26.3 (0.165.0+26.3 or newer)
- YetAnotherConfigLib (YACL) for 26.3
- Java 25

*Mod Menu is optional (used to open the in-game config screen).*

## Building from Source
1. Ensure Java 25 and Gradle 9.5+ are installed.
2. Adjust `yacl_version` and `modmenu_version` in `gradle.properties` if needed for your local setup.
3. Run `gradle build` — the compiled `.jar` will be output to `build/libs/`.
