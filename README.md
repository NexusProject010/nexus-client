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


## Visual menu rework

The `feature/nexus-visual-rework` branch contains a redesigned in-game menu. Option controls read and display the current Minecraft setting and are disabled when the option is not available in that Minecraft version. The visual menu branch is under CI validation and is not yet part of the main release.
