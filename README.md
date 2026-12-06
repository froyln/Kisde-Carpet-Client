<div align="center">

# Kisde-Carpet

**A Minecraft 1.12.2 Carpet mod for singleplayer (with rules, commands and WorldEdit — no server required) and client companion for Kisde-Carpet servers (schematic paste/save/sharing, inventory previews and displays).**

[![Minecraft 1.12.2](https://img.shields.io/badge/Minecraft-1.12.2-green)](https://github.com/froyln/Kisde-Carpet)
[![Java 8](https://img.shields.io/badge/Java-8-blue)](https://github.com/froyln/Kisde-Carpet)

</div>

---

## Getting started

1. Use Minecraft 1.12.2, Java 8 and LiteLoader, with MaLiLib 0.54.0, Litematica 0.31.4, Tweakeroo 0.31.0 and MiniHUD 0.41.1.
2. Set `JAVA_HOME` to a Java 8 installation. Run `./gradlew build --offline` with the pinned MaLiLib and Litematica binaries available in the instance mods directory. Pass `-PinstanceModsDir=/path/to/mods/1.12.2` to use another instance.
3. Install `build/libs/Kisde-Carpet.litemod` in `mods/1.12.2`. Remove the old `Bullet-Carpet.litemod` so only one copy loads.
4. **Singleplayer**: Open any singleplayer world with cheats enabled and run `/carpet` — no dedicated server is required.
5. **Multiplayer**: Connect to a [Kisde-Carpet server](https://github.com/froyln/Kisde-Carpet) to use server-side rules and assisted features such as `schematicSave`, `schematicPaste`, `schematicPasteNoUpdates`, `schematicShare` and `pcaProtocol`.

An offline build requires the legacy Gradle/ForgeGradle dependencies to be cached already. A first build can use `./gradlew build` to resolve them. `setupDecompWorkspace` is not required.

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
| `alwaysSetPlayerIntoSurvival` | `false` |  | Always sets joining players into survival mode |
| `antiCheatSpeed` | `false` |  | Prevents players from rubberbanding when moving too fast |
| `bedrockDropsAsItem` | `false` |  | Bedrock drops as an item when broken |
| `bedSetSpawn` | `false` |  | Right-clicking a nearby bed sets your respawn point even during the day or near monsters |
| `blockPlacementIgnoreEntity` | `false` |  | Creative players can place blocks inside entities. |
| `breedingMountingDisabled` | `false` |  | Prevents mounting animals when holding their breeding food |
| `cakeAlwaysEat` | `false` |  | Players can always eat cake even when full |
| `calmNetherFires` | `false` |  | Permanent fires on netherrack/magma do not schedule random updates |
| `cameraModeDisableSpectatePlayers` | `false` |  | Disables players in /c spectator mode from spectating other players |
| `cameraModeRestoreLocation` | `true` |  | Restores player position when returning from /c camera mode with /s |
| `cameraModeSurvivalRestrictions` | `false` |  | Restricts using /c in survival mode while falling, burning, or in danger |
| `carefulBreak` | `false` |  | Sneaking while breaking blocks sends drops to your inventory; requires /subscribe carefulBreak |
| `carefulDrop` | `false` |  | Killing entities while sneaking sends drops to your inventory; requires /subscribe carefulDrop |
| `castSuppressorCrashFix` | `false` |  | Converts ClassCastException in suppression-guarded block updates into suppression exceptions |
| `chorusFruitShootable` | `false` |  | Arrows and projectiles break Chorus Flowers on impact |
| `combinePotionDuration` | `0` |  | Combines potion durations when drinking multiple potions, capped in gameticks (0 = off) |
| `combineXPOrbs` | `false` |  | Nearby XP orbs combine into larger orbs |
| `commandAutosave` | `true` |  | Enables /autosave command to check ticks until the next autosave |
| `commandBlockInfo` | `true` |  | Enables /blockinfo command to inspect block state, light, power and tile entities |
| `commandCameramode` | `true` |  | Enables /c and /s camera mode shortcuts |
| `commandChunk` | `true` |  | Enables /chunk command to inspect and manage chunks |
| `commandCluster` | `false` |  | Enables /cluster command for hash-cluster calculations |
| `commandControlPlayer` | `false` |  | Enables OP-only /controlplayer <name|stop> for fake players |
| `commandDig-All` | `false` |  | Enables /dig-all to display total recorded blocks mined |
| `commandDistance` | `true` |  | Enables /distance command to measure in-game distance between coordinates |
| `commandEnderchest` | `false` |  | Enables /enderchest command to open your ender chest anywhere |
| `commandEntityInfo` | `true` |  | Enables /entityinfo command to inspect entities |
| `commandFillBiome` | `true` |  | Enables /fillbiome command to change biomes in an area |
| `commandGM` | `false` |  | Enables self-only /gmc, /gms, /gma and /gmsp gamemode shortcuts |
| `commandGMC` | `false` |  | Enables /c command to switch into spectator mode |
| `commandGMS` | `false` |  | Enables /s command to switch into survival mode |
| `commandGrow` | `true` |  | Enables /grow command to apply growth/bonemeal ticks to a block |
| `commandHat` | `false` |  | Enables /hat to equip one held item on your head |
| `commandInventory` | `false` |  | Enables /view <inv|echest> <player> to inspect inventories |
| `commandLagspike` | `false` |  | Enables /lagspike command for manually induced lag spikes |
| `commandLazyChunkBehavior` | `false` |  | Enables /lazychunkbehavior command |
| `commandLifeTime` | `true` |  | Enables /lifetime entity lifetime tracking and statistics |
| `commandLight` | `true` |  | Enables /light command to inspect and refresh block/sky light |
| `commandLoadedChunks` | `true` |  | Enables /loadedchunks command to report loaded chunk counts |
| `commandLog` | `true` |  | Enables /log command to display TPS, MSPT and mobcaps in the HUD |
| `commandMore` | `false` |  | Enables /more to fill your held item to its maximum stack size |
| `commandPerimeterInfo` | `true` |  | Enables /perimeterinfo command to scan for spawnable spots around a position |
| `commandPing` | `true` |  | Enables /ping for players to get their ping |
| `commandPlayer` | `true` |  | Enables /player command to spawn and control fake players |
| `commandProfile` | `true` |  | Enables /profile command to profile server tick performance |
| `commandPublicScoreboard` | `true` |  | Enables /scoreboardPublic for non-OP scoreboard display toggling |
| `commandRemoveEntity` | `true` |  | Enables /removeentity command to remove matched non-player entities |
| `commandRepopulate` | `false` |  | Enables /repopulate command to repopulate chunks |
| `commandRNG` | `true` |  | Enables /rng command to inspect world seed and chunk RNG |
| `commandSpawn` | `true` |  | Enables /spawn command to inspect mobcaps and spawned entities |
| `commandStructure` | `true` |  | Enables /structure command to inspect nearby structures |
| `commandTick` | `true` |  | Enables /tick command to control game speed, freeze, step, and warp |
| `commandTicktimes` | `true` |  | Enables /ticktimes command to inspect recent server MSPT and TPS |
| `commandUnload` | `true` |  | Enables /unload command to inspect or queue chunk unloads |
| `commandVillage` | `true` |  | Enables /village command to query village information |
| `commandWaypoint` | `true` |  | Enables /waypoint command to save and teleport to named locations |
| `creativeNoClip` | `false` |  | Creative players can fly through blocks |
| `creativeNoClipNoEntityCollision` | `false` |  | Disables entity collision for flying creative players. |
| `creativeNoClipNoPortals` | `false` |  | Prevents flying creative players from entering Nether and End portals. |
| `creativeOneHitKill` | `false` |  | Creative players kill only the attacked entity in one hit. |
| `creativeOneHitKillArea` | `false` |  | Creative players kill entities in one hit; sneaking also kills nearby entities. |
| `creativeOpenContainerForcibly` | `false` |  | Creative players can open physically blocked containers. |
| `ctrlQCraftingFix` | `false` |  | Ctrl+Q on crafting output drops the entire crafted stack |
| `desertShrubs` | `false` |  | Saplings turn into dead shrubs in hot biomes when no water is nearby |
| `dimensionLoading` | `false` |  | Keeps Nether and End dimensions ticking even when no players are inside |
| `disableAnvilXpLimit` | `false` |  | Allows anvil operations costing 40 or more levels; still charges the full XP cost |
| `disableBedrockPlacement` | `false` |  | Prevents players from placing bedrock blocks |
| `disableBlockSelfChecks` | `false` |  | Suppresses block added and break callbacks during block replacement |
| `disableBookBan` | `false` |  | Disables the NBT packet size limit that causes book banning |
| `disableEnchantmentCap` | `false` |  | Allows /enchant and anvil combining above normal enchantment levels, up to 32767 |
| `disableLightUpdates` | `false` |  | Skips light propagation checks for technical testing |
| `disablePlayerCollision` | `false` |  | Disables entity-to-player pushing collisions |
| `disableSpawnChunks` | `false` |  | Prevents spawn chunks from staying loaded |
| `disableUpdateSuppressionLogging` | `false` |  | Logs update suppression tasks as one line instead of a stack trace |
| `disableWandering` | `false` |  | Disables passive mob wandering AI |
| `dismountFix` | `false` |  | Fixes dismount behavior that leads to ghost riders |
| `displayMobAI` | `false` |  | Displays active mob AI tasks in their custom nametag |
| `doorDeregistrationTime` | `1200` |  | Customizable village door deregistration time in ticks |
| `doubleRetraction` | `false` |  | Restores 1.8 piston double retraction behavior |
| `duplicationFixItemFrame` | `false` |  | Prevents item frame duplication when broken by pistons/explosions |
| `duplicationFixMovingRail` | `false` |  | Prevents moving rail duplication with pistons |
| `duplicationFixMovingTNT` | `false` |  | Prevents moving TNT duplication with pistons |
| `elytraCheckFix` | `false` |  | Fixes elytra deployment check on the server |
| `endGatewayCooldown` | `true` |  | Toggle for end gateway cooldown |
| `explosionNoBlockDamage` | `false` |  | Explosions won't destroy blocks |
| `extendedConnectivity` | `false` |  | Extends quasi-connectivity range for pistons and dispensers |
| `fakePlayerDropInventoryOnKill` | `false` |  | Drops fake player inventories on /player kill or /kill, even with keepInventory |
| `fakePlayerFallDamage` | `true` |  | Toggle whether fake players take fall damage |
| `fakePlayerStats` | `false` |  | Fake players record statistics in the world |
| `farmlandBug` | `false` |  | Prevents falling entities from trampling farmland |
| `fillLimit` | `32768` |  | Customizable fill/clone volume limit |
| `fillUpdates` | `true` |  | fill/clone commands cause block updates |
| `flippinCactus` | `false` |  | Players can flip and rotate blocks when holding a cactus |
| `freezeBlockEventsOnTickFreeze` | `true` |  | Freezes queued block events during tick freeze |
| `freezeVillageChanges` | `false` |  | Freezes village door and structure updates |
| `golemCap` | `true` |  | Enables iron golem population cap in villages |
| `golemCounter` | `true` |  | Enables /golem command to query iron golem counts |
| `golemSwimFix` | `false` |  | Disables village golem swimming AI bug |
| `hardcodeTNTangle` | `-1.0` |  | Sets the horizontal random angle on TNT for debugging of TNT contraptions |
| `hopperCounters` | `off` |  | Hoppers pointing to wool will count items passing through them |
| `hopperCountersUnlimitedSpeed` | `false` |  | Wool counter hoppers transfer without normal cooldown. |
| `hopperNoItemCost` | `false` |  | Wool above a hopper lets it supply items without consuming them. |
| `huskSpawningInTemples` | `false` |  | Husks spawn inside Desert Temples |
| `ignoreEntityWhenPlacing` | `false` |  | Allows placing blocks inside entities in any gamemode |
| `instantDrinkPotion` | `false` |  | Potions are consumed instantly |
| `instantFallingFlag` | `false` |  | Sets BlockFalling.fallInstantly to true, making falling blocks fall instantly |
| `instantScheduling` | `false` |  | Executes 0-delay scheduled block ticks immediately |
| `maxEntityCollisions` | `0` |  | Limits entity-to-entity collisions per tick (0 = vanilla unlimited) |
| `mergeTNT` | `false` |  | Merges stationary primed TNT entities with the same fuse |
| `observersDoNonUpdate` | `false` |  | Observers do not cause block updates when pulsing |
| `opPlayerNoCheat` | `false` |  | Blocks OP players from using gamemode, tp, teleport, give, setblock and summon |
| `oreUpdateSuppressor` | `false` |  | Emerald ore receiving a block update throws a StackOverflowError, simulating an update suppressor |
| `playerSit` | `false` |  | Sit after three quick sneaks while on the ground. |
| `playerSkullsByChargedCreeper` | `false` |  | Players killed by charged creepers drop their skull |
| `portalSuffocationFix` | `false` |  | Prevents suffocation when teleporting through Nether portals |
| `pushLimit` | `12` |  | Customizable piston push limit |
| `quasiConnectivity` | `true` |  | Pistons, droppers and dispensers react if block above them is powered |
| `railPowerLimit` | `9` |  | Customizable powered rail power range |
| `redstoneOreRedirectsDust` | `false` |  | Redstone dust visually and functionally connects to redstone ore |
| `reloadFakePlayers` | `false` |  | Saves and reloads active fake players across singleplayer world restarts |
| `removeConnectionTimeout` | `false` |  | Removes the 30-second keep-alive connection timeout on LAN |
| `removeFakePlayerSkins` | `false` |  | Removes skins from fake players to avoid Mojang API lookups |
| `removeTNTVelocity` | `false` |  | Removes all initial velocity from primed TNT |
| `renewableDragonEggs` | `false` |  | Respawned Ender Dragons drop a new Dragon Egg on death |
| `renewableElderGuardians` | `false` |  | Guardians struck by lightning turn into Elder Guardians |
| `renewablePackedIce` | `false` |  | Falling anvils crush stacked ice blocks into packed ice |
| `repeaterPoweredTerracotta` | `false` |  | Glazed terracotta behind a repeater multiplies its delay |
| `scoreboardStats` | `false` |  | Enables /sb command to display scoreboard statistics |
| `shulkerSpawningInEndCities` | `false` |  | Shulkers can respawn inside End Cities |
| `signComparatorOutput` | `false` |  | Signs with a number 0-15 on the first line emit comparator signal strength |
| `silverFishDropGravel` | `false` |  | Silverfish drop a gravel item when breaking out of a block |
| `sleepingThreshold` | `100` |  | Percentage of players required to sleep to skip the night |
| `spectatorsDontLoadChunks` | `false` |  | Spectators do not load or generate chunks |
| `stackableEmptyShulkerBoxes` | `false` |  | Empty shulker boxes can stack when dropped or broken |
| `structureBlockLimit` | `32` |  | Customizable structure block size limit |
| `summonNaturalLightning` | `false` |  | Allows summoning natural lightning bolts with /summon lightning_bolt |
| `tickingAreas` | `false` |  | Enables /tickingarea command to keep chunks loaded |
| `tickVillages` | `true` |  | Enables village and village siege ticking |
| `tileTickLimit` | `65536` |  | Customizable scheduled tile tick limit per tick |
| `TNTAdjustableRandomAngle` | `false` |  | Enables adjustable random angle behavior for primed TNT |
| `TNTdoesNotPrime` | `false` |  | Prevents existing TNT from priming on redstone neighbor updates |
| `TNTDoNotUpdate` | `false` |  | TNT doesn't update when placed against a power source |
| `tntFuseLength` | `80` |  | Customizable TNT fuse length in ticks |
| `tntPrimerMomentumRemoved` | `false` |  | Removes random TNT momentum when primed |
| `tntRandomRange` | `-1.0` |  | Sets the TNT explosion raycast random value (-1 for vanilla random) |
| `totallyNoBlockUpdates` | `false` |  | Suppresses block neighbor, observer and comparator notifications |
| `tpAcrossDimensions` | `true` |  | Allows /tp to teleport players across dimensions |
| `updateSuppressionCrashFix` | `false` |  | Prevents StackOverflowError update suppressors from crashing the game |
| `updateTabEveryGametick` | `false` |  | Updates the /log HUD tab footer every gametick instead of every second |
| `villagerInventoryDropFix` | `false` |  | Villagers drop their inventory items when killed |
| `worldEdit` | `false` |  | Enables WorldEdit commands (//wand, //set, //copy, //paste, //undo, etc.) in singleplayer |
| `worldEditItemFrameFix` | `false` |  | Preserves item frame attachments when WorldEdit copies or moves entities. |
| `xpNoCooldown` | `false` |  | Players absorb XP instantly, without delay |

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
