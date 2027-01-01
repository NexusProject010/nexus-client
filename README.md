# NEXUS CLIENT

A free, community-built Minecraft Java client project using Fabric.

## Supported Minecraft versions

- `v1_21_4` — Minecraft Java 1.21.4
- `v1_21_11` — Minecraft Java 1.21.11

Each version is built separately. Never install a JAR into a different Minecraft version.

## Requirements

- JDK 21
- Gradle (the repository currently uses the installed Gradle command)
- Internet access for Gradle to resolve Minecraft and Fabric dependencies

## Build on Windows

Open the project root in IntelliJ IDEA and run:

```powershell
gradle :v1_21_4:build
gradle :v1_21_11:build
```

The JARs are written to each version's `build/libs/` folder.

## Automatic builds

GitHub Actions builds both Minecraft targets on pushes to the main and feature branches, and on pull requests to main. Download the generated JARs from the successful workflow run's Artifacts section.

## Nexus Launcher prototype

The first browser interface is in [launcher/](launcher/). When GitHub Pages is enabled for this branch, it can be opened at the repository's `/launcher/` path.

The prototype currently provides navigation, version selection, live Modrinth search, project links and local PNG skin preview. It does **not** yet install Minecraft or mods, authenticate with Microsoft, or apply cosmetics to an account. A native Windows launcher and secure installation backend are still under development.

## Safety and compatibility

- Use official Microsoft sign-in flows only; never paste passwords or access tokens into third-party pages.
- Review mod compatibility, dependencies and licenses before installing.
- Capes, emotes and accessories may require compatible mods and may not be visible to players without the same system.
- Core Nexus features are intended to remain free. Third-party mods and assets remain subject to their creators' licenses.

Nexus Client is an independent project and is not affiliated with Mojang Studios or Microsoft.


## In-game visual client

The `feature/nexus-visual-rework` branch contains the current in-game visual client implementation for both supported Minecraft versions.

### Menu and HUD

- Open the in-game menu with **Right Shift**.
- Toggle Fullbright / Gamma with **G**.
- Four menu sections: World, Camera, HUD and Quality.
- The menu shows live Minecraft option values and disables controls when a setting is unavailable in the running version.
- A top-center status island displays FPS, network ping when available, and Kyiv / Moscow clocks.
- A coordinate HUD displays the player's block position.
- Coordinate HUD, status island, biome / dimension HUD, player status HUD, compass HUD, and keystrokes HUD preferences are saved in `config/nexus-client.properties`.
- The player status HUD draws compact live health, hunger, and armor meters along the lower-left edge. The compass HUD shows the player's current cardinal direction. The keystrokes HUD highlights live WASD and jump input.

### Available controls

- **World:** gamma, view distance, entity distance, lightning flash visibility, darkness effect, entity outlines.
- **Camera:** field of view, view bobbing, auto jump, distortion effect, damage tilt.
- **HUD:** chat opacity, chat scale, text background opacity, GUI scale, toggle sprint, coordinates, status island, biome / dimension, player health / food / armor meters, compass direction, and live WASD / jump keystrokes, armor durability bars, and held-item durability.
- **Quality:** entity shadows, enchantment glint speed and strength, biome blend, toggle sneak, low-end PC optimization, cloud render mode, particle quality, vertical sync, FPS limit, mipmap levels.

The low-end optimization preset stores the previous values for the settings it changes and restores them when switched off. Option availability can vary between Minecraft versions.

This branch is still being validated by GitHub Actions and is not yet merged into the main release. A successful compile is not a substitute for in-game testing; runtime behavior and visual polish still need verification.


### Additional HUD module
- Biome / Dimension HUD: displays the current biome and dimension, with a persistent toggle in the HUD category.

- Active Effects HUD: displays currently active potion effects, amplifier levels, and remaining duration; toggleable in HUD settings.
- Armor Durability HUD: displays durability remaining for equipped armor pieces with warning colors.
- Held Item Durability HUD: displays the main-hand tool's remaining durability and a compact progress bar.
- Custom Crosshair Accent: adds a minimal mint crosshair overlay with dark outlines and a center marker; it can be toggled in HUD settings and is saved in the client config.
- Attack Cooldown HUD: shows live attack-charge percentage and a compact readiness bar beneath the crosshair, with a ready-state accent; toggleable and saved in the client config.

- Low Health Warning: a pulsing banner appears at three hearts or less, except in Creative and Spectator modes.
- Totem Counter HUD: counts totems in the inventory and offhand and highlights an empty count.
- Low Durability Warning: warns when the held item or equipped armor reaches 15% durability or less.

These three HUD modules have individual persistent toggles in the HUD category. They are implemented in both supported source sets; live in-game behavior still needs manual verification.
- Target HUD: displays the name and live health bar of a living entity under the crosshair; toggleable and persistent in HUD settings.
- Hit Marker: briefly draws a clean cross-shaped indicator when the tracked living entity under the crosshair loses health or absorption. The module has a persistent HUD toggle.

- Global accent themes: the Quality category includes an Accent Color Theme selector. Click it to cycle Mint, Purple, Blue, Rose, Orange and Ice. The selected palette is saved in `config/nexus-client.properties` and recolors the client menu, HUD accents, custom crosshair, keystrokes and other accent elements. Health/danger indicators retain semantic warning colors for readability.

- HUD panel opacity: the HUD category includes a `HUD Panel Opacity` selector with four transparency levels (50%, 63%, 75%, 88%). It applies to the custom HUD panel backgrounds and is saved in `config/nexus-client.properties`.

- Global HUD scale: the HUD category includes a `HUD Scale` selector with five presets (75%, 85%, 100%, 115%, 125%). It scales all Nexus custom HUD visuals together around the screen center and persists in `config/nexus-client.properties`.

- Custom crosshair size: the HUD category includes a `Crosshair Size` selector with Small, Normal and Large presets. It changes the arm length and spacing of the accent crosshair, persists in `config/nexus-client.properties`, and follows the selected accent palette.
