# Nexus Client feature roadmap

## Build targets

- Minecraft Java 1.21.4 — separate Fabric build.
- Minecraft Java 1.21.11 — separate Fabric build.
- Java 21.

## Client milestones

### 1. Core
- Module registry with categories, enabled state, keybinds, and per-module settings.
- ClickGUI with search, category navigation, and persistent local settings.
- Shared visual style and version-specific compatibility checks.

### 2. First functional modules
- Fullbright.
- Crosshair customization.
- Block overlay.
- Armor and effects HUD.
- Keystrokes HUD.

A module is listed as available only after its behavior is implemented and tested on both target versions. A visible switch alone does not count as a working feature.

### 3. Visuals and cosmetics
- Custom hand animations and render options.
- Hit particles, hit color, hit sound, and hitbox display customization.
- Trails, jump circles, world particles, time/world visual customization.
- China hat, Nimbus, and other optional cosmetic accessories.

### 4. Utilities
- Elytra/fast item swap, totem tracker, item scroller, lock slot, item highlighter, predictions, and streamer mode.
- Auto-eat, auto-potion, auto-respawn, and reconnect helpers only where they are safe, transparent, and permitted by the server.
- Server-specific helpers only after checking the server's rules and supported interfaces. No anti-cheat bypasses or exploit automation.

## Definition of done

For each feature:
1. It has real behavior, not a placeholder toggle.
2. Settings and keybinds work and persist.
3. It is tested in the exact Minecraft version it targets.
4. It fails safely when a dependency or required game state is missing.
5. The release notes state any limitations.
