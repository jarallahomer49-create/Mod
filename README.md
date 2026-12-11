# Creature Shift: 40 Original Forms

A Fabric mod for Minecraft 26.3 featuring forty original creature forms. Collect the required items to unlock forms, transform, and use creature abilities. Player unlocks and tutorial progress are saved per world.

The food collection now has 89 prepared dishes, including burgers, shawarma, pizza, and Saudi and Yemeni recipes such as kabsa, mandi, madfoon, saleeg, jareesh, fahsa, mugalgal, areeka, aseeda, and bint al-sahn. Every dish can be crafted ready to eat without a furnace, and red, green, yellow, or blue dye creates a color-only version. Plant tomato, lettuce, rice, pepper, corn, and onion seeds on farmland for fresh ingredients. Village and shipwreck chests contain food and seeds, and each player receives a recipe guide book on first join. Wholesome meals and treats have different nutrition values; perishable meals spoil after two in-game days in a player's inventory, and eating spoiled food causes hunger and nausea.

## Requirements

- Minecraft 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API
- Java 25 or newer

## Controls

| Key | Action |
| --- | --- |
| G or O | Open the creature archive |
| M | Revert to base form |
| R | Use the active form's ability |
| Double-tap Jump | Fly while in a flying form |

Controls can be remapped under **Options → Controls → Creature Shift**. Gravemantle and Nullstar can perform extra mid-air jumps. Use the archive's field guide for unlock instructions.

## Build

Run `./gradlew build` on macOS/Linux or `gradlew.bat build` on Windows. The mod jar is created in `build/libs`.

## Notes

The archive includes all 40 entries in `AlienData`. Transformation appearance state is synchronized to connected clients. GeckoLib loads each creature's model and texture from matching resource keys under `assets/omnitrix/geckolib/models/creatures` and `assets/omnitrix/textures/entity/creatures`. The resource pack includes forty individually profiled, original Blockbench-compatible models and shared locomotion animations.

GeckoLib 5.5.7 is required for Minecraft 26.3 and is declared as a mod dependency.
