# The Abyss: Deep Ocean

A NeoForge 1.21.11 Java mod project (Java 21, ModDevGradle).

## 1.21.11 build compatibility fixes

This source includes fixes for NeoForge 1.21.11 API changes: automatic event-bus selection, the `Level.isClientSide()` accessor, entity `snapTo(...)` positioning, `Entity.level()` server-level access, typed written-book page components, and removal of an obsolete world-border warning call.

## What is included

- A custom ocean dimension with build height from Y=-320 to Y=63.
- A 5,000 x 5,000 block world border centered at X=1000, Z=1000.
- Procedural underwater terrain with broad seafloor ridges, lower trenches, gravel beds, and a bedrock floor.
- A custom Abyss Ocean biome with vanilla spawn lists cleared so the custom depth creatures define the encounters.
- Automatic entry when a player reaches Overworld X=1000, Z=1000 (within a small radius).
- `/abyss enter` and `/abyss return` commands.
- Progressive Darkness at lower depths.
- Four depth-based creature types:
  - **Abyss Drifter** — shallow, harmless, curious squid.
  - **Lantern Ray** — mid-depth glowing watcher.
  - **Trench Stalker** — large, passive guardian-like creature.
  - **The Leviathan** — enormous elder guardian that only targets a player at or below Y=-240 and within 13 blocks.
- Five deep-sea structures that generate once when a player explores near their locations: a survey outpost, pelagic research station, trench observation lab, THALASSA archive, and Leviathan containment annex.
- Pressurized, air-filled rooms with reinforced prismarine/deepslate walls, tinted-glass windows, iron doors, sea lanterns, and research areas.
- Interactive lecterns containing written books. Their logs describe creature behavior, the Lantern Ray migration, the Trench Stalkers, Project THALASSA, and the Leviathan warning protocols.
- A craftable four-piece **Deep Diver** armor set: helmet, chestplate, leggings, and boots. The complete set grants Water Breathing and Dolphin's Grace while the wearer is underwater. It does not cancel the Abyss Darkness effect.

## Depth progression

| Depth | Creatures and atmosphere |
|---|---|
| Y 63 to -79 | Calm upper water with curious Abyss Drifters |
| Y -80 to -159 | Drifters and glowing Lantern Rays |
| Y -160 to -239 | Larger Trench Stalkers and Lantern Rays; they watch and wander without attacking |
| Y -240 and deeper | Rare Leviathan sightings. A Leviathan only becomes hostile to a player who is at or below Y -240 and within 13 blocks |

## Deep Diver crafting recipes

Craft each armor piece in a normal crafting table. The finished four-piece set is required for the underwater suit bonuses.

Use this key in the 3x3 crafting grid: `I` = iron ingot, `C` = copper ingot, `G` = glass, `L` = leather, and `.` = empty slot.

**Helmet**
```text
I G I
C L C
. . .
```

**Chestplate**
```text
C I C
I L I
C . C
```

**Leggings**
```text
I L I
C . C
I . I
```

**Boots**
```text
I . I
C L C
. . .
```

The armor is repaired with items in the vanilla `minecraft:repairs_iron_armor` item tag.

## Research structures and lore

Structures are placed on the deep seabed at five fixed exploration sites distributed around the center of the ocean. They are generated the first time a player gets close enough and their chunks are loaded. Each site has its own hidden one-time generation marker, so returning to an already generated station does not rebuild it.

Look for the lecterns inside each structure. The books can be opened and read in-game. The archive and containment annex contain the main clues about why the scientists abandoned the deepest trench.

## Build requirements

- Minecraft Java Edition 1.21.11
- NeoForge 21.11.48
- Java 21
- Internet connection for the first build (Gradle and Minecraft/NeoForge dependencies are downloaded automatically)

## Build on Windows

1. Install Java 21 if it is not already installed.
2. Extract this folder.
3. Double-click `build.bat`. It downloads Gradle 9.2.1 on its first run, then builds the mod using the NeoForge 1.21.11 ModDevGradle toolchain.
4. When it finishes, the JAR will be in `build/libs/theabyss-1.1.0.jar`.
5. Put that JAR in your Minecraft `mods` folder. Install the matching NeoForge 1.21.11 client/server first.

## Build on Linux / Chromebook Linux

From a terminal in this folder:

```bash
chmod +x build.sh
./build.sh
```

## Entering and leaving

- Travel to Overworld X=1000, Z=1000 to enter automatically.
- `/abyss enter` teleports you to the ocean surface.
- `/abyss return` takes you back to the Overworld near the entrance.

## Notes

This is a source project, not a precompiled JAR. The custom creature appearances currently reuse Minecraft's built-in squid, glow-squid, guardian, and elder-guardian models (scaled for the larger species); bespoke Blockbench models, animations, and textures are not included yet. The Deep Diver suit has custom item icons and equipment textures. The current execution environment does not have Gradle installed and cannot download the NeoForge/Gradle dependencies, so the JAR has not been compiled or game-tested here. Run `build.bat` on your PC; if Gradle reports a compile or registry error, send the complete error text and the project can be corrected.

The dimension is separate from the Overworld because vanilla Overworld height does not extend to Y=-300. The coordinate entrance preserves the requested X/Z location while the custom dimension provides the extra vertical depth.
