# Ptero Mod

Fabric mod for Minecraft Java 26.1.1.

## First item: Kanapka

- Stack size: 64
- Consume time: 1 second
- Strength I: 15 seconds
- Regeneration II: 5 seconds
- Fire Resistance I: 30 seconds
- Texture: 32x32 PNG with transparent background
- Creative tab: Food & Drinks

## Build

Requires Java 25 and Gradle 9.4.0.

Run:

```bash
gradle build
```

The distributable mod JAR will be in `build/libs/`.

A GitHub Actions workflow is included. After pushing this project to GitHub,
open the Actions tab and download the `PteroMod-JAR` artifact from a successful
build run.
