<div align="center">

# Kisde-Carpet

**A Minecraft 1.12.2 Carpet mod for singleplayer (with rules, commands and WorldEdit — no server required) and client companion for Kisde-Carpet servers (schematic paste/save/sharing, inventory previews and displays).**

[![Minecraft 1.12.2](https://img.shields.io/badge/Minecraft-1.12.2-green)](https://github.com/froyln/Kisde-Carpet)
[![Java 8](https://img.shields.io/badge/Java-8-blue)](https://github.com/froyln/Kisde-Carpet)

</div>

---

## Getting started

1. Use Minecraft 1.12.2 with [Ornithe](https://ornithemc.net/) (Fabric Loader), [Ornithe Standard Libraries](https://modrinth.com/mod/osl), MaLiLib 0.60.2 and Litematica 0.40.1. MaLiLib and Litematica are on [masa's download page](https://masa.dy.fi/mcmods/client_mods/?mcver=1.12.2).
2. Download the `.jar` file from the [latest release](https://github.com/froyln/Kisde-Carpet-Client/releases/latest).
3. Install it in the instance's `mods/` folder. Keep only one copy of the mod there.
4. **Singleplayer**: Open any singleplayer world with cheats enabled and run `/carpet` — no dedicated server is required.
5. **Multiplayer**: Connect to a [Kisde-Carpet server](https://github.com/froyln/Kisde-Carpet) to use server-side rules and assisted features such as `schematicSave`, `schematicPaste`, `schematicPasteNoUpdates`, `schematicShare` and `pcaProtocol`.

The LiteLoader version is on the [`liteloader`](../../tree/liteloader) branch and is no longer developed.

To build the mod: Use JDK 25:

```bash
./gradlew build
```

The mod is written to `build/libs/kisdecarpet-ornithe-1.12.2-<version>.jar`. The build also runs the checks in `src/test`. `libs/worldedit-6.1-bundle.jar` is WorldEdit 6.1 (LGPL-3.0) with its libraries, which the mod includes.

## Singleplayer Carpet & WorldEdit

Kisde-Carpet works in singleplayer just like Carpet on newer Minecraft versions — without needing a separate server:

- **Rules & per-world config**: Use `/carpet`, `/carpet list [category]`, `/carpet <rule> <value>`, `/carpet setDefault <rule> <value>` and `/carpet removeDefault <rule>`. Permanent defaults are saved per world in `<save>/carpet.conf` and reset automatically when switching worlds or joining remote servers.
- **123 built-in rules**: Includes Kisde-Carpet rules (`bedSetSpawn`, `creativeOneHitKill`, `creativeOneHitKillArea`, `creativeNoClipNoPortals`, `creativeNoClipNoEntityCollision`, `creativeOpenContainerForcibly`, `blockPlacementIgnoreEntity`, `playerSit`, `endGatewayCooldown`, `disableAnvilXpLimit`, `disableEnchantmentCap`, `hopperCountersUnlimitedSpeed`, `hopperNoItemCost`, `carefulDrop`, `opPlayerNoCheat`, `commandGM`, `commandHat`, `commandMore`, `commandLifeTime`, `commandDig-All`, `worldEditItemFrameFix`), VasTech rules (`TNTdoesNotPrime`, `disableLightUpdates`, `tickVillages`, `freezeBlockEventsOnTickFreeze`, `totallyNoBlockUpdates`, `disableUpdateSuppressionLogging`, `signComparatorOutput`), and core Carpet 1.12.2 rules (`hopperCounters`, `creativeNoClip`, `flippinCactus`, `quasiConnectivity`, `pushLimit`, `railPowerLimit`, `fillLimit`, `fillUpdates`, `tntFuseLength`, `explosionNoBlockDamage`, `xpNoCooldown`, `combineXPOrbs`, `ctrlQCraftingFix`, `carefulBreak`, `stackableEmptyShulkerBoxes`, `renewableDragonEggs`, `shulkerSpawningInEndCities`, `huskSpawningInTemples`, and more).
- **56 native commands**: `/carpet`, `/player`, `/controlplayer`, `/tick`, `/counter`, `/scounter`, `/subscribe`, `/gmc`, `/gms`, `/gma`, `/gmsp`, `/c`, `/s`, `/hat`, `/more`, `/distance`, `/ping`, `/blockinfo`, `/entityinfo`, `/loadedchunks`, `/autosave`, `/ticktimes`, `/fillbiome`, `/grow`, `/enderchest`, `/waypoint`, `/spawn`, `/lifetime`, `/unload`, `/unload13`, `/perimeterinfo`, `/removeentity`, `/dig-all`, `/chunk`, `/cluster`, `/colon`, `/debugcarpet`, `/debuglogger`, `/feel`, `/golem`, `/lagspike`, `/lazychunkbehavior`, `/light`, `/log`, `/palette`, `/profile`, `/repopulate`, `/rng`, `/sb`, `/scoreboardPublic`, `/structure`, `/tickingarea`, `/tnt`, `/view`, `/village` and `/zetblock`.
- **Bundled WorldEdit 6.1**: Run `/carpet worldEdit true` (or `/carpet setDefault worldEdit true`) to enable full WorldEdit in singleplayer (`//wand`, `//pos1`, `//pos2`, `//set`, `//replace`, `//copy`, `//paste`, `//rotate`, `//flip`, `//stack`, `//move`, `//undo`, `//redo`, `//sphere`, `//cyl`, `//brush`, `//schem`, etc.), with WorldEditCUI selection rendering and `worldEditItemFrameFix` support.

## Available singleplayer rules

Browse all 123 registered singleplayer rules below. Defaults apply before `carpet.conf` overrides; `/carpet <rule>` shows details and accepted values.

<details>
<summary>Show all 123 rules, defaults and categories</summary>

| Rule | Default | Categories | Description |
| :--- | :--- | :--- | :--- |
| `1.8Spawning` | `false` | EXPERIMENTAL | Using old 1.8 spawning rules: always 4 mobs per pack and honoring entity collisions while spawning |
| `alwaysSetPlayerIntoSurvival` | `false` | EXPERIMENTAL | Always sets joining players into survival mode |
| `antiCheatSpeed` | `false` | CREATIVE, SURVIVAL | Prevents players from rubberbanding when moving too fast |
| `asyncBeaconUpdates` | `false` | EXPERIMENTAL | Beacons send out async block updates when powered |
| `autoCraftingDropper` | `false` | EXPERIMENTAL, FEATURE | Droppers pointing into a crafting table auto-craft recipes from their 3x3 inventory |
| `bedrockDropsAsItem` | `false` | EXPERIMENTAL | Bedrock drops as an item when broken |
| `bedSetSpawn` | `false` | SURVIVAL, KISDE | Right-clicking a nearby bed sets your respawn point even during the day or near monsters |
| `blockPlacementIgnoreEntity` | `false` | CREATIVE, KISDE | Creative players can place blocks inside entities. |
| `blockStateSyncing` | `false` | BUGFIX | Fixes block states in F3 debug mode not updating for hoppers, droppers and dispensers |
| `boundingBoxFix` | `false` | BUGFIX | Structure bounding boxes (i.e. witch huts) will generate and serialize accurately |
| `breedingMountingDisabled` | `false` | BUGFIX | Prevents mounting animals when holding their breeding food |
| `cakeAlwaysEat` | `false` | CREATIVE | Players can always eat cake even when full |
| `calmNetherFires` | `false` | EXPERIMENTAL | Permanent fires on netherrack/magma do not schedule random updates |
| `cameraModeDisableSpectatePlayers` | `false` | COMMANDS | Disables players in /c spectator mode from spectating other players |
| `cameraModeRestoreLocation` | `true` | COMMANDS, SURVIVAL | Restores player position when returning from /c camera mode with /s |
| `cameraModeSurvivalRestrictions` | `false` | COMMANDS, SURVIVAL | Restricts using /c in survival mode while falling, burning, or in danger |
| `carefulBreak` | `false` | FEATURE, SURVIVAL | Sneaking while breaking blocks sends drops to your inventory; requires /subscribe carefulBreak |
| `carefulDrop` | `false` | FEATURE, SURVIVAL, KISDE | Killing entities while sneaking sends drops to your inventory; requires /subscribe carefulDrop |
| `castSuppressorCrashFix` | `false` | BUGFIX, VASTECH | Converts ClassCastException in suppression-guarded block updates into suppression exceptions |
| `chorusFruitShootable` | `false` | FEATURE, SURVIVAL | Arrows and projectiles break Chorus Flowers on impact |
| `combinePotionDuration` | `0` | FEATURE | Combines potion durations when drinking multiple potions, capped in gameticks (0 = off) |
| `combineXPOrbs` | `false` | CREATIVE, SURVIVAL | Nearby XP orbs combine into larger orbs |
| `commandAutosave` | `true` | COMMANDS | Enables /autosave command to check ticks until the next autosave |
| `commandBlockInfo` | `true` | COMMANDS | Enables /blockinfo command to inspect block state, light, power and tile entities |
| `commandCameramode` | `true` | COMMANDS | Enables /c and /s camera mode shortcuts |
| `commandChunk` | `true` | COMMANDS | Enables /chunk command to inspect and manage chunks |
| `commandCluster` | `false` | COMMANDS, CREATIVE, VASTECH | Enables /cluster command for hash-cluster calculations |
| `commandControlPlayer` | `false` | COMMANDS, KISDE | Enables OP-only /controlplayer <name|stop> for fake players |
| `commandDig-All` | `false` | COMMANDS, KISDE | Enables /dig-all to display total recorded blocks mined |
| `commandDistance` | `true` | COMMANDS | Enables /distance command to measure in-game distance between coordinates |
| `commandEnderchest` | `false` | COMMANDS, EXPERIMENTAL | Enables /enderchest command to open your ender chest anywhere |
| `commandEntityInfo` | `true` | COMMANDS | Enables /entityinfo command to inspect entities |
| `commandFillBiome` | `true` | COMMANDS, CREATIVE | Enables /fillbiome command to change biomes in an area |
| `commandGM` | `false` | COMMANDS, CREATIVE, KISDE | Enables self-only /gmc, /gms, /gma and /gmsp gamemode shortcuts |
| `commandGMC` | `false` | COMMANDS, CREATIVE | Enables /c command to switch into spectator mode |
| `commandGMS` | `false` | COMMANDS, CREATIVE | Enables /s command to switch into survival mode |
| `commandGrow` | `true` | COMMANDS, CREATIVE | Enables /grow command to apply growth/bonemeal ticks to a block |
| `commandHat` | `false` | COMMANDS, CREATIVE, KISDE | Enables /hat to equip one held item on your head |
| `commandInventory` | `false` | COMMANDS, EXPERIMENTAL | Enables /view <inv|echest> <player> to inspect inventories |
| `commandLagspike` | `false` | COMMANDS | Enables /lagspike command for manually induced lag spikes |
| `commandLazyChunkBehavior` | `false` | COMMANDS | Enables /lazychunkbehavior command |
| `commandLifeTime` | `true` | COMMANDS, KISDE | Enables /lifetime entity lifetime tracking and statistics |
| `commandLight` | `true` | COMMANDS | Enables /light command to inspect and refresh block/sky light |
| `commandLoadedChunks` | `true` | COMMANDS | Enables /loadedchunks command to report loaded chunk counts |
| `commandLog` | `true` | COMMANDS | Enables /log command to display TPS, MSPT and mobcaps in the HUD |
| `commandMore` | `false` | COMMANDS, CREATIVE, KISDE | Enables /more to fill your held item to its maximum stack size |
| `commandPerimeterInfo` | `true` | COMMANDS | Enables /perimeterinfo command to scan for spawnable spots around a position |
| `commandPing` | `true` | COMMANDS | Enables /ping for players to get their ping |
| `commandPlayer` | `true` | COMMANDS | Enables /player command to spawn and control fake players |
| `commandProfile` | `true` | COMMANDS | Enables /profile command to profile server tick performance |
| `commandPublicScoreboard` | `true` | COMMANDS | Enables /scoreboardPublic for non-OP scoreboard display toggling |
| `commandRemoveEntity` | `true` | COMMANDS, CREATIVE | Enables /removeentity command to remove matched non-player entities |
| `commandRepopulate` | `false` | COMMANDS | Enables /repopulate command to repopulate chunks |
| `commandRNG` | `true` | COMMANDS | Enables /rng command to inspect world seed and chunk RNG |
| `commandSpawn` | `true` | COMMANDS | Enables /spawn command to inspect mobcaps and spawned entities |
| `commandStructure` | `true` | COMMANDS | Enables /structure command to inspect nearby structures |
| `commandTick` | `true` | COMMANDS | Enables /tick command to control game speed, freeze, step, and warp |
| `commandTicktimes` | `true` | COMMANDS | Enables /ticktimes command to inspect recent server MSPT and TPS |
| `commandUnload` | `true` | COMMANDS | Enables /unload command to inspect or queue chunk unloads |
| `commandVillage` | `true` | COMMANDS | Enables /village command to query village information |
| `commandWaypoint` | `true` | COMMANDS | Enables /waypoint command to save and teleport to named locations |
| `creativeNoClip` | `false` | CREATIVE | Creative players can fly through blocks |
| `creativeNoClipNoEntityCollision` | `false` | CREATIVE, KISDE | Disables entity collision for flying creative players. |
| `creativeNoClipNoPortals` | `false` | CREATIVE, KISDE | Prevents flying creative players from entering Nether and End portals. |
| `creativeOneHitKill` | `false` | CREATIVE, KISDE | Creative players kill only the attacked entity in one hit. |
| `creativeOneHitKillArea` | `false` | CREATIVE, KISDE | Creative players kill entities in one hit; sneaking also kills nearby entities. |
| `creativeOpenContainerForcibly` | `false` | CREATIVE, KISDE | Creative players can open physically blocked containers. |
| `ctrlQCraftingFix` | `false` | BUGFIX, SURVIVAL | Ctrl+Q on crafting output drops the entire crafted stack |
| `desertShrubs` | `false` | FEATURE, SURVIVAL | Saplings turn into dead shrubs in hot biomes when no water is nearby |
| `dimensionLoading` | `false` | FEATURE | Keeps Nether and End dimensions ticking even when no players are inside |
| `disableAnvilXpLimit` | `false` | SURVIVAL, KISDE | Allows anvil operations costing 40 or more levels; still charges the full XP cost |
| `disableBedrockPlacement` | `false` | FEATURE | Prevents players from placing bedrock blocks |
| `disableBlockSelfChecks` | `false` | EXPERIMENTAL, CREATIVE, VASTECH | Suppresses block added and break callbacks during block replacement |
| `disableBookBan` | `false` | BUGFIX | Disables the NBT packet size limit that causes book banning |
| `disableEnchantmentCap` | `false` | CREATIVE, KISDE | Allows /enchant and anvil combining above normal enchantment levels, up to 32767 |
| `disableLightUpdates` | `false` | CREATIVE, VASTECH | Skips light propagation checks for technical testing |
| `disablePlayerCollision` | `false` | CREATIVE, EXPERIMENTAL | Disables entity-to-player pushing collisions |
| `disableSpawnChunks` | `false` | CREATIVE | Prevents spawn chunks from staying loaded |
| `disableUpdateSuppressionLogging` | `false` | BUGFIX, VASTECH | Logs update suppression tasks as one line instead of a stack trace |
| `disableVillagerQueue` | `false` | EXPERIMENTAL | Disables the village door ticking queue so all queued villager positions process every tick |
| `disableWandering` | `false` | CREATIVE | Disables passive mob wandering AI |
| `dismountFix` | `false` | BUGFIX | Fixes dismount behavior that leads to ghost riders |
| `dispenserMinecartFiller` | `false` | EXPERIMENTAL, FEATURE | Minecarts can be filled with hoppers, chests, TNT and furnaces by dispensers |
| `dispenserWaterBottle` | `false` | EXPERIMENTAL, FEATURE | Water bottles in dispensers fill with water when dispensed with water in front |
| `displayMobAI` | `false` | CREATIVE | Displays active mob AI tasks in their custom nametag |
| `doorDeregistrationTime` | `1200` | CREATIVE | Customizable village door deregistration time in ticks |
| `doubleRetraction` | `false` | EXPERIMENTAL | Restores 1.8 piston double retraction behavior |
| `doubleTileTickSchedulingFix` | `false` | BUGFIX | Fixes double tile tick scheduling |
| `duplicationFixGravityBlocks` | `false` | BUGFIX | Fixes duplication of items when using gravity blocks through portals |
| `duplicationFixItemFrame` | `false` | BUGFIX | Prevents item frame duplication when broken by pistons/explosions |
| `duplicationFixLogout` | `false` | BUGFIX | Fixes duplication of items when players drop items on the ground and log out at the same time |
| `duplicationFixMovingCarpets` | `false` | BUGFIX | Fixes duplication of carpets when pushed by pistons |
| `duplicationFixMovingRail` | `false` | BUGFIX | Prevents moving rail duplication with pistons |
| `duplicationFixMovingTNT` | `false` | BUGFIX | Prevents moving TNT duplication with pistons |
| `duplicationFixPortalEntitys` | `false` | BUGFIX | Fixes duplication of items when entities enter end portals and die the same time |
| `duplicationFixRidingEntitys` | `false` | BUGFIX | Fixes duplication of entities when players log out riding entities in unloaded chunks |
| `duplicationFixUpdateSuppression` | `false` | BUGFIX | Fixes duplication of blocks when using update suppression |
| `elytraCheckFix` | `false` | BUGFIX | Fixes elytra deployment check on the server |
| `elytraTradable` | `false` | FEATURE, SURVIVAL | Elytras can be traded by Leatherworker villagers |
| `enableStableLCGNetherEnd` | `false` | EXPERIMENTAL | Disables snow, ice and lightning in nether and end for stable LCG |
| `endGatewayCooldown` | `true` | SURVIVAL, KISDE | Toggle for end gateway cooldown |
| `endRNG` | `false` | EXPERIMENTAL | Turning end city RNG manipulation on or off |
| `entityTrackerFix` | `false` | BUGFIX | Fixes minecarts and boats not tracking properly when players ride them |
| `explosionNoBlockDamage` | `false` | TNT | Explosions won't destroy blocks |
| `extendedConnectivity` | `false` | EXPERIMENTAL | Extends quasi-connectivity range for pistons and dispensers |
| `extremeBehaviours` | `false` | EXPERIMENTAL | Edge cases are as frequent as common cases, for testing only |
| `fakePlayerDropInventoryOnKill` | `false` | FEATURE, KISDE | Drops fake player inventories on /player kill or /kill, even with keepInventory |
| `fakePlayerFallDamage` | `true` | CREATIVE, KISDE | Toggle whether fake players take fall damage |
| `fakePlayerStats` | `false` | FEATURE | Fake players record statistics in the world |
| `fallingMovementOptimization` | `false` | OPTIMIZATIONS | Optimizes falling block entity movement when using cannons by caching identical consecutive movement |
| `farmlandBug` | `false` | EXPERIMENTAL | Prevents falling entities from trampling farmland |
| `fillLimit` | `32768` | CREATIVE | Customizable fill/clone volume limit |
| `fillUpdates` | `true` | CREATIVE | fill/clone commands cause block updates |
| `fixedPearlBugs` | `false` | BUGFIX | Fixes ender pearl bugs removing them when players relog, similar to 1.15 |
| `flippinCactus` | `false` | CREATIVE, SURVIVAL | Players can flip and rotate blocks when holding a cactus |
| `flyingMachineTransparent` | `false` | CREATIVE | Transparent observers, TNT and redstone blocks. May cause lighting artifacts |
| `freezeBlockEventsOnTickFreeze` | `true` | CREATIVE, VASTECH | Freezes queued block events during tick freeze |
| `freezeVillageChanges` | `false` | CREATIVE | Freezes village door and structure updates |
| `golemCap` | `true` | CREATIVE | Enables iron golem population cap in villages |
| `golemCounter` | `true` | COMMANDS, CREATIVE | Enables /golem command to query iron golem counts |
| `golemRNG` | `false` | EXPERIMENTAL | Use alternate RNG to prevent RNG manipulation of golem spawns |
| `golemSwimFix` | `false` | CREATIVE, BUGFIX | Disables village golem swimming AI bug |
| `hardcodeTNTangle` | `-1.0` | TNT | Sets the horizontal random angle on TNT for debugging of TNT contraptions |
| `hopperCounters` | `off` | COMMANDS, CREATIVE, FEATURE | Hoppers pointing to wool will count items passing through them |
| `hopperCountersUnlimitedSpeed` | `false` | CREATIVE, KISDE | Wool counter hoppers transfer without normal cooldown. |
| `hopperNoItemCost` | `false` | CREATIVE, SURVIVAL, KISDE | Wool above a hopper lets it supply items without consuming them. |
| `huskSpawningInTemples` | `false` | FEATURE, EXPERIMENTAL | Husks spawn inside Desert Temples |
| `ignoreEntityWhenPlacing` | `false` | CREATIVE | Allows placing blocks inside entities in any gamemode |
| `instantDrinkPotion` | `false` | FEATURE, CREATIVE | Potions are consumed instantly |
| `instantFallingFlag` | `false` | CREATIVE | Sets BlockFalling.fallInstantly to true, making falling blocks fall instantly |
| `instantScheduling` | `false` | CREATIVE | Sets scheduledUpdatesAreImmediate to true on all worlds so repeaters, comparators, observers and similar components update instantly |
| `itemDesynchFix` | `false` | BUGFIX | Fixes item desynchs when transferring items |
| `limitITTupdates` | `0` | BUGFIX | A limiter for updates happening on the main thread to prevent crashes on instant tile tick (0 = off) |
| `maxEntityCollisions` | `0` | EXPERIMENTAL | Limits entity-to-entity collisions per tick (0 = vanilla unlimited) |
| `mergeTNT` | `false` | TNT | Merges stationary primed TNT entities with the same fuse |
| `netherRNG` | `false` | EXPERIMENTAL | Turning nether fortress RNG manipulation on or off |
| `noteBlockImitationOf1.13` | `false` | EXPERIMENTAL | Note blocks have update capabilities behaviour from 1.13 |
| `observerPoweredTerracotta` | `false` | EXPERIMENTAL, FEATURE | Observer delays depend on stained hardened clay aka terracotta on which they are placed |
| `observersDoNonUpdate` | `false` | CREATIVE | Observers do not cause block updates when pulsing |
| `opPlayerNoCheat` | `false` | COMMANDS, KISDE | Blocks OP players from using gamemode, tp, teleport, give, setblock and summon |
| `optimizedDespawnRange` | `false` | OPTIMIZATIONS | Skips spawning in worlds with no eligible chunks and immediately removes mobs that would despawn |
| `optimizedTileEntityRemoval` | `false` | OPTIMIZATIONS | Optimizes tile entity removal from the world using identity set lookups |
| `oreUpdateSuppressor` | `false` | CREATIVE | Emerald ore receiving a block update throws a StackOverflowError, simulating an update suppressor |
| `playerChunkLoadingFix` | `false` | BUGFIX | Fixes player position truncation causing chunks to load with one block offset to chunk borders |
| `playerSit` | `false` | CREATIVE, KISDE | Sit after three quick sneaks while on the ground. |
| `playerSkullsByChargedCreeper` | `false` | FEATURE, SURVIVAL | Players killed by charged creepers drop their skull |
| `playersTurningInvisibleFix` | `false` | BUGFIX | Fixes players turning invisible when dying or using portals (MC-92916) |
| `portalSuffocationFix` | `false` | BUGFIX | Prevents suffocation when teleporting through Nether portals |
| `pushLimit` | `12` | CREATIVE | Customizable piston push limit |
| `quasiConnectivity` | `true` | CREATIVE | Pistons, droppers and dispensers react if block above them is powered |
| `railPowerLimit` | `9` | CREATIVE | Customizable powered rail power range |
| `redstoneOreRedirectsDust` | `false` | EXPERIMENTAL, FEATURE | Redstone dust visually and functionally connects to redstone ore |
| `relaxedBlockPlacement` | `false` | CREATIVE, SURVIVAL | Pumpkins and fence gates can be placed in mid air |
| `reloadEntitySpeedlossFix` | `false` | BUGFIX | Fixes the speed loss on entities after reload |
| `reloadFakePlayers` | `false` | FEATURE | Saves and reloads active fake players across singleplayer world restarts |
| `removeConnectionTimeout` | `false` | BUGFIX | Removes the 30-second keep-alive connection timeout on LAN |
| `removeFakePlayerSkins` | `false` | FEATURE | Removes skins from fake players to avoid Mojang API lookups |
| `removeTNTVelocity` | `false` | CREATIVE, TNT | Removes all initial velocity from primed TNT |
| `renewableDragonEggs` | `false` | EXPERIMENTAL, FEATURE | Respawned Ender Dragons drop a new Dragon Egg on death |
| `renewableElderGuardians` | `false` | EXPERIMENTAL, FEATURE | Guardians struck by lightning turn into Elder Guardians |
| `renewablePackedIce` | `false` | EXPERIMENTAL, SURVIVAL | Falling anvils crush stacked ice blocks into packed ice |
| `repeaterPoweredTerracotta` | `false` | EXPERIMENTAL, CREATIVE | Glazed terracotta behind a repeater multiplies its delay |
| `rotatorBlock` | `false` | EXPERIMENTAL, FEATURE | Cactus in dispensers rotates blocks |
| `scoreboardStats` | `false` | COMMANDS, SURVIVAL | Enables /sb command to display scoreboard statistics |
| `sendDuplicateEntitiesToClients` | `false` | EXPERIMENTAL | Sends invisible duplicate UUID entities to clients |
| `setBlockCanPlaceLitObservers` | `false` | CREATIVE | Preserves the powered metadata bit when placing observers with commands |
| `shulkerSpawningInEndCities` | `false` | FEATURE, EXPERIMENTAL | Shulkers can respawn inside End Cities |
| `signComparatorDisplay` | `false` | CREATIVE, FEATURE | Standing signs on emerald blocks display received redstone power |
| `signComparatorOutput` | `false` | CREATIVE, VASTECH | Signs with a number 0-15 on the first line emit comparator signal strength |
| `silverFishDropGravel` | `false` | EXPERIMENTAL, SURVIVAL | Silverfish drop a gravel item when breaking out of a block |
| `simulatePermaloader` | `false` | CREATIVE, EXPERIMENTAL | When true, the game acts as if a permaloader is running and keeps loaded chunks from unloading |
| `sleepingThreshold` | `100` | SURVIVAL | Percentage of players required to sleep to skip the night |
| `spectatorsDontLoadChunks` | `false` | CREATIVE, EXPERIMENTAL | Spectators do not load or generate chunks |
| `spongeRandom` | `false` | EXPERIMENTAL, FEATURE | Sponge responds to random ticks (dries in sunlight, wets near water/rain) |
| `stackableEmptyShulkerBoxes` | `false` | SURVIVAL, FEATURE | Empty shulker boxes can stack when dropped or broken |
| `stackableShulkersPlayerInventory` | `false` | FEATURE, SURVIVAL | Allows empty shulker boxes to stack in the player inventory |
| `structureBlockLimit` | `32` | CREATIVE | Customizable structure block size limit |
| `structuresReplaceEntities` | `false` | CREATIVE | Structure blocks remove entities in the bounding box when load entity option is enabled |
| `summonNaturalLightning` | `false` | CREATIVE | Allows summoning natural lightning bolts with /summon lightning_bolt |
| `tickingAreas` | `false` | COMMANDS, CREATIVE, EXPERIMENTAL | Enables /tickingarea command to keep chunks loaded |
| `tickVillages` | `true` | CREATIVE, VASTECH | Enables village and village siege ticking |
| `tileTickLimit` | `65536` | SURVIVAL, CREATIVE | Customizable scheduled tile tick limit per tick |
| `TNTAdjustableRandomAngle` | `false` | TNT | Enables adjustable random angle behavior for primed TNT |
| `TNTdoesNotPrime` | `false` | CREATIVE, TNT, VASTECH | Prevents existing TNT from priming on redstone neighbor updates |
| `TNTDoNotUpdate` | `false` | CREATIVE, TNT | TNT doesn't update when placed against a power source |
| `tntFuseLength` | `80` | CREATIVE, TNT | Customizable TNT fuse length in ticks |
| `TNTmovementOptimization` | `false` | OPTIMIZATIONS, TNT | Optimizes TNT movement when using cannons by caching identical consecutive movement |
| `tntPrimerMomentumRemoved` | `false` | CREATIVE, TNT | Removes random TNT momentum when primed |
| `tntRandomRange` | `-1.0` | TNT | Sets the TNT explosion raycast random value (-1 for vanilla random) |
| `totallyNoBlockUpdates` | `false` | EXPERIMENTAL, CREATIVE, VASTECH | Suppresses block neighbor, observer and comparator notifications |
| `tpAcrossDimensions` | `true` | CREATIVE | Allows /tp to teleport players across dimensions |
| `updateSuppressionCrashFix` | `false` | BUGFIX | Prevents StackOverflowError update suppressors from crashing the game |
| `updateTabEveryGametick` | `false` | EXPERIMENTAL | Updates the /log HUD tab footer every gametick instead of every second |
| `viewDistance` | `0` | CREATIVE | Changes the view distance of the integrated server (0 = use client setting, 2-32) |
| `villagerInventoryDropFix` | `false` | BUGFIX | Villagers drop their inventory items when killed |
| `villagerQueueLength` | `64` | EXPERIMENTAL | Sets the length of the villager door-check queue (default 64) |
| `villagersRandomStart` | `false` | OPTIMIZATIONS | Delays the first door check of villagers instead of running instantly |
| `villagerTickingRate` | `0` | EXPERIMENTAL | Changes villager ticking rate. Set 0 for default 70-119 rate |
| `worldEdit` | `false` | COMMANDS, CREATIVE | Enables WorldEdit commands (//wand, //set, //copy, //paste, //undo, etc.) in singleplayer |
| `worldEditItemFrameFix` | `false` | CREATIVE, BUGFIX, KISDE | Preserves item frame attachments when WorldEdit copies or moves entities. |
| `xpNoCooldown` | `false` | CREATIVE | Players absorb XP instantly, without delay |

</details>

## Multiplayer server companion

When connected to a Kisde-Carpet server, the mod also acts as the client companion for server-controlled rules and integrations (`schematicSave`, `schematicPaste`, `schematicPasteNoUpdates`, `schematicShare`, `pcaProtocol`, `disableAnvilXpLimit`, etc.):

When connected to a Kisde-Carpet server with `schematicShare` enabled, open
Litematica's main menu and choose **Shared schematics** to browse, load, upload,
update, rename or remove server shares. All players can upload; authors and operators
can manage their shares. Each shared row has Load, Update, Rename and Remove
controls; placement rows also provide a Share button. Scroll with the mouse
wheel or drag the scrollbar to browse larger libraries. Loading a shared placement adds a local schematic
overlay and does not place blocks. See the server's [shared schematics guide](https://github.com/froyln/Kisde-Carpet/blob/staging/docs/usage/shared-schematics.rst).

Litematica Auto/server save captures server blocks and block entities, including inventories and sign text. Enable **Save entities** to include non-player entities and their passengers, including pigs riding minecarts. In-memory capture includes entities automatically. Update both server and companion client for entity capture. Scheduled ticks are not captured. Paste detects the server automatically and follows Litematica's command rate, layers, transforms and replacement settings. Use replacement `all` to restore NBT in existing blocks. Entity command paste preserves riding groups, but retains native limitations for other entity metadata. Riding groups that exceed the 256-character summon command limit are rejected. Capture works in every game mode. Operators use server capture; non-operators use normal Litematica client capture, including Auto/server and in-memory saves. Client capture only contains data available to the client. Paste still requires OP permission and creative mode. The server rules `schematicSave` and `schematicPaste` control container contents only: when off, blocks and other block-entity metadata remain available. The save screen disables **Save inventories** while `schematicSave` is off. With inventory paste off, new containers are empty and existing same-block container contents are preserved.

Tweakeroo and Litematica world inventory overlays refresh server contents while rendered. The schematic inventory is the saved inventory. MiniHUD uses the server's existing Carpet structure data.

The rename retains existing packet channels and internal compatibility identifiers. Without a paired server, ordinary Litematica client behavior remains available; vanilla paste does not preserve inventory NBT.

The companion keeps the **Total** entry above player rows in `/sb` statistics sidebars, including tied scores and temporary updates, and displays its name in bold. Stored names and score values are preserved; this display fix requires the companion on each viewing client.

The companion displays full anvil costs and honors `disableAnvilXpLimit`. Costs above 32767 levels require this updated companion; the server rejects those operations safely for older clients and still charges the full XP cost.

Local schematic loading has no Kisde-imposed NBT array size cap. Large schematics still need enough memory allocated to Minecraft.

## Documentation

See the server's [integration guide](https://github.com/froyln/Kisde-Carpet/blob/staging/docs/usage/server-integrations.rst) for permissions, limits, no-update behavior and supported data. This companion is a separate client project; never install it on the server.
