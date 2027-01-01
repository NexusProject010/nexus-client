# Nexus Launcher — implementation plan

Nexus Launcher is a separate desktop application. The Fabric client mod and the launcher have different jobs: the mod runs inside Minecraft; the launcher installs and manages game files before Minecraft starts.

## Product goals

- Free to use. No paid subscription, premium cosmetics, or paid feature locks.
- Support the project's two Java targets: Minecraft 1.21.4 and 1.21.11, each with its own Fabric profile and compatible mod folder.
- Show the selected Minecraft version, Fabric loader, installed mods, and available disk space.
- Let players search, inspect, install, update, disable, and remove mods from inside the launcher.
- Keep downloads attributable to their original authors and providers. Show project page, license, game-version compatibility, and loader compatibility before install.
- Provide a cosmetics page for player skins, capes, emotes, and accessories, with preview and clear ownership/source information.
- Save launcher settings locally and allow backup/restore.

## Free mod catalogue

The first integration target should be the public Modrinth API. Search and metadata can be used without charging users. The launcher must check each project's declared Minecraft versions, loaders, dependencies, and license. CurseForge can be considered only through its official supported API and applicable terms; do not scrape it or bypass API restrictions.

Downloads must be user-visible, use HTTPS, verify file hashes when supplied, and never silently replace an installed file. Present a confirmation before changing the mods folder.

## Cosmetics

- Skin: support importing a local PNG and previewing it; account upload/application depends on the player's Microsoft/Minecraft authentication and the supported official flow.
- Cape: display and equip only capes the player is entitled to use, or clearly label third-party cosmetic systems and their compatibility. Never promise a universal cape visible to every player.
- Emotes and accessories: initially support client-side cosmetics only when a compatible, explicitly installed mod provides them. Nexus must not imply that other players can see them unless they use the same compatible system.
- Keep all optional cosmetic packs free in the Nexus catalogue. Do not bundle copyrighted assets without permission.

## Security and privacy

- Do not ask users to paste Microsoft passwords, session tokens, or account credentials into Nexus.
- Use the official Microsoft/Xbox/Minecraft sign-in flow if authentication is implemented.
- Do not run downloaded JARs as standalone programs. Install only into the selected Minecraft profile's mods folder.
- Do not disable antivirus, bypass server anti-cheat, or hide automation from server staff.
- Provide an uninstall/restore path and explain every file operation.

## Technical phases

1. **Foundation:** desktop launcher shell, version/profile selector, local settings, safe file operations.
2. **Mod browser:** Modrinth search, compatibility filtering, install/update/remove, dependency handling, download verification.
3. **Cosmetics:** local skin preview/import; authenticated skin application where supported; compatible free cape/emote/accessory integrations.
4. **Integration:** detect Nexus Fabric profiles, open game, show installed client version, link to release downloads.
5. **Release:** Windows packaging first, then other operating systems; publish checksums and source.

## Current status

This file defines the intended product. It is not a claim that a launcher, online catalogue, account sign-in, or cosmetics service has already been implemented.
