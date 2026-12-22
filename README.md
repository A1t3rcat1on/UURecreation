# Unstable Universe Recreation (UURecreation)

Fabric mod for Minecraft Java 1.21.11.

## Build
Requires Java 21 and Gradle 9.7.1:

```bash
gradle build
```

The remapped mod JAR is produced in `build/libs/`.

## Current alpha status (0.1.0-alpha)
- Registers the `/unstable version` command.
- `/unstable load <build>` safely extracts `world/unstable-builds/<build>.zip` into `world/unstable-staged/<build>/`.
- ZIP path traversal entries are rejected.

**Important:** this is only the first build pipeline and ZIP-staging milestone. It does not yet merge the staged chunks into the live world, restore entities/POI/data, or provide `/unstable tp`. Do not treat staging as a completed map restore.

Build packs belong in the server world's `unstable-builds` folder, for example:
`world/unstable-builds/2v1000.zip`.

A GitHub Actions workflow builds the JAR on pushes to `main` and manual workflow runs. Download the artifact named `UURecreation-1.21.11` from the Actions run.
