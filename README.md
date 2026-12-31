# NEXUS CLIENT

A custom Minecraft Java Edition client-side mod built with Fabric.

## Supported Minecraft versions

The project has two independent Gradle subprojects and produces a separate JAR for each game version:

- `v1_21_4` — Minecraft Java 1.21.4
- `v1_21_11` — Minecraft Java 1.21.11

Do not mix the two JARs. Install each one only into the matching Minecraft + Fabric profile.

## Requirements

- JDK 21
- IntelliJ IDEA Community Edition (recommended)
- Internet connection for Gradle to download Minecraft/Fabric dependencies

## Build on Windows

Open the project root in IntelliJ IDEA and import it as a Gradle project. Then run in the terminal:

```powershell
gradle :v1_21_4:build
gradle :v1_21_11:build
```

The JARs will be generated separately in each subproject's `build/libs/` folder.

## Important

This is the starter source project, not a finished launcher or full client yet. GitHub Pages can host a Nexus website/download page, but it cannot run Minecraft Java in a browser.

Fabric version pins are starting points. Before a public release, update each subproject's Fabric Loader, Fabric API and Loom versions to the recommended versions for its exact Minecraft version using the official Fabric tooling/docs.

Nexus Client is independent and is not affiliated with Mojang Studios or Microsoft.
