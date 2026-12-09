# Omnitrix: 40 Aliens Arsenal

A Fabric mod for Minecraft 26.3. Collect the required items to unlock aliens, transform, and use alien abilities. Player unlocks and tutorial progress are saved per world.

## Requirements

- Minecraft 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API
- Java 25 or newer

## Controls

| Key | Action |
| --- | --- |
| G or O | Open the alien selector |
| M | Revert to human form |
| R | Use the active alien's power |
| Double-tap Jump | Fly while transformed into a flying alien |

The Omnitrix keys can be remapped under **Options → Controls → Omnitrix**. Gravattack and Alien X can perform extra mid-air jumps. Use the selector's guide for unlock instructions.

## Build

Run `./gradlew build` on macOS/Linux or `gradlew.bat build` on Windows. The mod jar is created in `build/libs`.

## Notes

The selector includes all 40 entries in `AlienData`. Transformation appearance state is synchronized to connected clients. Third-person alien overlays use color-coded base forms with a distinct procedural silhouette motif for each entry; these are original geometric interpretations, not lore-accurate or individually sculpted models. The first-person wrist device and available item models use simple procedural geometry and vanilla textures.
