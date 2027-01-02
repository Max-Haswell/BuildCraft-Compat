# BuildCraft Compat

BuildCraft Compat is a collection of optional integration layers between [BuildCraft](https://github.com/GTNewHorizons/BuildCraft) (1.7.10, GTNH fork) and a wide range of third-party mods. Every integration is its own module: it is only loaded when the target mod is present, and each module can be enabled or disabled individually in the config.

## Highlights

- **Builder (schematic) support** for blocks and tile entities from 15+ mods, including multipart/microblock containers with per-part requirements and rotation handling.
- **Crop handlers** so BuildCraft farms can plant, sustain and harvest crops from AgriCraft, Natura, Witchery, Pam's HarvestCraft, Forestry and more.
- **Statements, triggers and pipes**: bundled-redstone gate statements for RedLogic/BluePower, MineFactoryReloaded triggers (plus the robot safari-net blacklist hook), and Forestry's propolis pipe for sorting bees.
- **UI integrations**: NEI recipe/usage handlers for the assembly table, integration table and refinery, a NEI GUI handler, and WAILA providers for engines, pipes and robots.
- **Scripting**: MineTweaker3 classes for the assembly table, refinery, fuels and programming table, with working undo support for recipe additions and removals.

## Modules

All 28 modules are registered in `BuildCraftCompat#preInit`. The "Config key" is the name under which the module can be toggled in `config/buildcraft/compat.cfg`.

| # | Config key | Target mod | Integration |
|---|------------|------------|-------------|
| 1 | `Witchery` | Witchery | Crop handler |
| 2 | `AppleMilkTea2` | AppleMilkTea² | Crop handler for right-click-harvestable crops |
| 3 | `AquaTweaks` | AquaTweaks | Registers BuildCraft blocks as aqua-connectable via IMC |
| 4 | `ForgeMultipart` | Forge Multipart | Builder schematics for multipart blocks |
| 5 | `Forestry` | Forestry | Builder schematics, crop handler, propolis pipe |
| 6 | `Railcraft` | Railcraft | Builder schematics (tracks, slabs, stairs, …) |
| 7 | `RedLogic` | RedLogic | Builder schematics, bundled-redstone statements |
| 8 | `ImmibisMicroblocks` | Immibis' Microblocks | Builder schematics for microblock containers |
| 9 | `MineFactoryReloaded` | MineFactory Reloaded | Gate triggers/actions, robot safari-net blacklist |
| 10 | `MineTweaker3` | MineTweaker 3 | Scripting: AssemblyTable, Refinery, Fuels, ProgrammingTable |
| 11 | `NotEnoughItems` | Not Enough Items | NEI recipe/usage handlers and GUI handler |
| 12 | `CarpentersBlocks` | Carpenter's Blocks | Builder schematics |
| 13 | `IronChest` | Iron Chest | Builder schematics |
| 14 | `Waila` | WAILA | Data providers (engines, pipes, robots, builder debug) |
| 15 | `BundledRedstone` | RedLogic / BluePower | Bundled-redstone gate statements |
| 16 | `AgriCraft` | AgriCraft | Crop handler |
| 17 | `PamHarvestCraft` | Pam's HarvestCraft | Crop handler |
| 18 | `BinnieMods` | Binnie's Mods | Builder schematics (ExtraTrees blocks etc.) |
| 19 | `EnderIO` | Ender IO | Compat hooks via IMC |
| 20 | `BigReactors` | Big Reactors | Builder schematics (reactor parts, fuel rods) |
| 21 | `factorization` | Factorization | Builder schematics, servo-rail placing |
| 22 | `ImmersiveEngineering` | Immersive Engineering | Builder schematics |
| 23 | `EnderStorage` | Ender Storage | Builder schematics |
| 24 | `ThermalExpansion` | Thermal Expansion | Builder schematics |
| 25 | `RemainInMotion` | Remain In Motion | Builder support for moving blocks |
| 26 | `Magical Crops` | Magical Crops | Crop handler |
| 27 | `Natura` | Natura | Crop handler |
| 28 | `ForbiddenMagic` | Forbidden Magic | Crop handler |

## Configuration

Modules are toggled under the `[modules]` section of `config/buildcraft/compat.cfg`; a module whose target mod is missing is never loaded regardless of the setting. A few modules expose extra options (for example `hideFacadeRecipes` for NEI and the Immibis microblocks `forbiddenClasses` list).

## Requirements

- Minecraft **1.7.10** with Forge **10.13.4.1614** or later
- BuildCraft **7.1.x** (GTNH fork)
- CodeChickenCore (pulled in transitively by the dependencies above)
- Any of the target mods listed in the module table (all optional)

## Building

```bash
./gradlew build   # compile, run tests and assemble the mod jar
./gradlew test    # unit/smoke tests only
./gradlew runClient
```

Optional-mod dependencies are declared as `compileOnly` in `dependencies.gradle`, so the mod compiles against all supported mods without needing them at runtime.
