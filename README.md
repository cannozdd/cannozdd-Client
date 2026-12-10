# CANNOZDD Client

A Minecraft 1.21 Fabric client project using Java 21.

## Current state

The repository currently contains an **original visual-only HUD starter**, not a ThunderHack source import or a complete client.

Implemented:
- CANNOZDD branding
- FPS counter
- Player coordinates
- Dark translucent HUD panel with cyan accent
- GitHub Actions build workflow that produces a JAR artifact when the build succeeds

Not implemented:
- ThunderHack's original HUD layout has not yet been ported.
- No combat automation, player targeting, anti-cheat bypass, or packet manipulation is included.
- A successful build and downloadable JAR have not yet been verified.

## Build

Use Java 21 and Gradle:

```sh
gradle build
```

The JAR is generated under `build/libs/`. GitHub Actions uploads it as the `cannozdd` artifact after a successful workflow run.

## License and attribution

The upstream project [ThunderHack-Recode](https://github.com/Pan4ur/ThunderHack-Recode) is GPL-3.0. This starter currently contains original HUD code and does not copy its implementation. The upstream license is retained here for reference while any future ported code must preserve its notices and comply with GPL-3.0.
