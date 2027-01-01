# Nexus Launcher — browser prototype

Open `index.html` locally or visit the repository's GitHub Pages path `/launcher/`.

## What works now
- Navigation between Home, Mods, Skins and Settings.
- Minecraft version selector for 1.21.4 / 1.21.11.
- Live search of Modrinth's public API, filtered to Fabric and selected Minecraft version.
- Links to each mod's Modrinth project page.
- Local PNG skin preview (the file is read by the browser and is not uploaded).

## Important limitations
This is a browser UI prototype, **not yet a native Windows launcher**. It does not install Minecraft, download/install JAR files into a game profile, sign in to Microsoft, or apply skins/capes/emotes to an account. Modrinth links open the project page so users can review files, dependencies and licenses before downloading. Never paste Microsoft passwords or access tokens into this prototype.

## Next engineering milestones
1. Native desktop shell and secure Microsoft device-code authentication.
2. Minecraft/Fabric profile manager and safe installation directory handling.
3. Modrinth version resolution, dependency installation, SHA-512 verification, enable/disable/remove and rollback.
4. Skin application through supported authenticated services; compatible cape/emote/accessory integrations.
5. Automated builds and tests for both supported Minecraft versions.
