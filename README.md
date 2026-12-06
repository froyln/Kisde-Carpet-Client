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
| --- | --- | --- | --- |
| `alwaysSetPlayerIntoSurvival` | `false` | experimental | Always sets joining players into survival mode |
| `antiCheatSpeed` | `false` | creative, survival | Prevents players from rubberbanding when moving too fast |
| `bedrockDropsAsItem` | `false` | experimental | Bedrock drops as an item when broken |
| `bedSetSpawn` | `false` | survival, kisde | Right-clicking a nearby bed sets your respawn point even during the day or near monsters |
| `blockPlacementIgnoreEntity` | `false` | creative, kisde | Creative players can place blocks inside entities. |
| `cakeAlwaysEat` | `false` | creative | Players can always eat cake even when full |
| `cameraModeRestoreLocation` | `true` | commands, survival | Restores player position when returning from /c camera mode with /s |
| `carefulBreak` | `false` | feature, survival | Sneaking while breaking blocks sends drops to your inventory; requires /subscribe carefulBreak |
| `carefulDrop` | `false` | feature, survival, kisde | Killing entities while sneaking sends drops to your inventory; requires /subscribe carefulDrop |
| `chorusFruitShootable` | `false` | feature, survival | Arrows and projectiles break Chorus Flowers on impact |
| `combineXPOrbs` | `false` | creative, survival | Nearby XP orbs combine into larger orbs |
| `commandAutosave` | `true` | commands | Enables /autosave command to check ticks until the next autosave |
| `commandBlockInfo` | `true` | commands | Enables /blockinfo command to inspect block state, light, power and tile entities |
| `commandCameramode` | `true` | commands | Enables /c and /s camera mode shortcuts |
| `commandChunk` | `true` | commands | Enables /chunk command to inspect and manage chunks |
| `commandCluster` | `false` | commands, creative, vastech | Enables /cluster command for hash-cluster calculations |
| `commandControlPlayer` | `false` | commands, kisde | Enables OP-only /controlplayer <name&#124;stop> for fake players |
| `commandDig-All` | `false` | commands, kisde | Enables /dig-all to display total recorded blocks mined |
| `commandDistance` | `true` | commands | Enables /distance command to measure in-game distance between coordinates |
| `commandEnderchest` | `false` | commands, experimental | Enables /enderchest command to open your ender chest anywhere |
| `commandEntityInfo` | `true` | commands | Enables /entityinfo command to inspect entities |
| `commandFillBiome` | `true` | commands, creative | Enables /fillbiome command to change biomes in an area |
| `commandGM` | `false` | commands, creative, kisde | Enables self-only /gmc, /gms, /gma and /gmsp gamemode shortcuts |
| `commandGMC` | `false` | commands, creative | Enables /c command to switch into spectator mode |
| `commandGMS` | `false` | commands, creative | Enables /s command to switch into survival mode |
| `commandGrow` | `true` | commands, creative | Enables /grow command to apply growth/bonemeal ticks to a block |
| `commandHat` | `false` | commands, creative, kisde | Enables /hat to equip one held item on your head |
| `commandInventory` | `false` | commands, experimental | Enables /view <inv&#124;echest> <player> to inspect inventories |
| `commandLagspike` | `false` | commands | Enables /lagspike command for manually induced lag spikes |
| `commandLazyChunkBehavior` | `false` | commands | Enables /lazychunkbehavior command |
| `commandLifeTime` | `true` | commands, kisde | Enables /lifetime entity lifetime tracking and statistics |
| `commandLight` | `true` | commands | Enables /light command to inspect and refresh block/sky light |
| `commandLoadedChunks` | `true` | commands | Enables /loadedchunks command to report loaded chunk counts |
| `commandLog` | `true` | commands | Enables /log command to display TPS, MSPT and mobcaps in the HUD |
| `commandMore` | `false` | commands, creative, kisde | Enables /more to fill your held item to its maximum stack size |
| `commandPerimeterInfo` | `true` | commands | Enables /perimeterinfo command to scan for spawnable spots around a position |
| `commandPing` | `true` | commands | Enables /ping for players to get their ping |
| `commandPlayer` | `true` | commands | Enables /player command to spawn and control fake players |
| `commandProfile` | `true` | commands | Enables /profile command to profile server tick performance |
| `commandPublicScoreboard` | `true` | commands | Enables /scoreboardPublic for non-OP scoreboard display toggling |
| `commandRemoveEntity` | `true` | commands, creative | Enables /removeentity command to remove matched non-player entities |
| `commandRepopulate` | `false` | commands | Enables /repopulate command to repopulate chunks |
| `commandRNG` | `true` | commands | Enables /rng command to inspect world seed and chunk RNG |
| `commandSpawn` | `true` | commands | Enables /spawn command to inspect mobcaps and spawned entities |
| `commandStructure` | `true` | commands | Enables /structure command to inspect nearby structures |
| `commandTick` | `true` | commands | Enables /tick command to control game speed, freeze, step, and warp |
| `commandTicktimes` | `true` | commands | Enables /ticktimes command to inspect recent server MSPT and TPS |
| `commandUnload` | `true` | commands | Enables /unload command to inspect or queue chunk unloads |
| `commandVillage` | `true` | commands | Enables /village command to query village information |
| `commandWaypoint` | `true` | commands | Enables /waypoint command to save and teleport to named locations |
| `creativeNoClip` | `false` | creative | Creative players can fly through blocks |
| `creativeNoClipNoEntityCollision` | `false` | creative, kisde | Disables entity collision for flying creative players. |
| `creativeNoClipNoPortals` | `false` | creative, kisde | Prevents flying creative players from entering Nether and End portals. |
| `creativeOneHitKill` | `false` | creative, kisde | Creative players kill only the attacked entity in one hit. |
| `creativeOneHitKillArea` | `false` | creative, kisde | Creative players kill entities in one hit; sneaking also kills nearby entities. |
| `creativeOpenContainerForcibly` | `false` | creative, kisde | Creative players can open physically blocked containers. |
| `ctrlQCraftingFix` | `false` | bugfix, survival | Ctrl+Q on crafting output drops the entire crafted stack |
| `desertShrubs` | `false` | feature, survival | Saplings turn into dead shrubs in hot biomes when no water is nearby |
| `disableAnvilXpLimit` | `false` | survival, kisde | Allows anvil operations costing 40 or more levels; still charges the full XP cost |
| `disableBedrockPlacement` | `false` | feature | Prevents players from placing bedrock blocks |
| `disableEnchantmentCap` | `false` | creative, kisde | Allows /enchant and anvil combining above normal enchantment levels, up to 32767 |
| `disableLightUpdates` | `false` | creative, vastech | Skips light propagation checks for technical testing |
| `disablePlayerCollision` | `false` | creative, experimental | Disables entity-to-player pushing collisions |
| `disableSpawnChunks` | `false` | creative | Prevents spawn chunks from staying loaded |
| `disableUpdateSuppressionLogging` | `false` | bugfix, vastech | Logs update suppression tasks as one line instead of a stack trace |
| `disableWandering` | `false` | creative | Disables passive mob wandering AI |
| `doorDeregistrationTime` | `1200` | creative | Customizable village door deregistration time in ticks |
| `endGatewayCooldown` | `true` | survival, kisde | Toggle for end gateway cooldown |
| `explosionNoBlockDamage` | `false` | tnt | Explosions won't destroy blocks |
| `fakePlayerDropInventoryOnKill` | `false` | feature, kisde | Drops fake player inventories on /player kill or /kill, even with keepInventory |
| `fakePlayerFallDamage` | `true` | creative, kisde | Toggle whether fake players take fall damage |
| `farmlandBug` | `false` | experimental | Prevents falling entities from trampling farmland |
| `fillLimit` | `32768` | creative | Customizable fill/clone volume limit |
| `fillUpdates` | `true` | creative | fill/clone commands cause block updates |
| `flippinCactus` | `false` | creative, survival | Players can flip and rotate blocks when holding a cactus |
| `freezeBlockEventsOnTickFreeze` | `true` | creative, vastech | Freezes queued block events during tick freeze |
| `golemCap` | `true` | creative | Enables iron golem population cap in villages |
| `golemCounter` | `true` | commands, creative | Enables /golem command to query iron golem counts |
| `golemSwimFix` | `false` | creative, bugfix | Disables village golem swimming AI bug |
| `hardcodeTNTangle` | `-1` | tnt | Sets the horizontal random angle on TNT for debugging of TNT contraptions |
| `hopperCounters` | `off` | commands, creative, feature | Hoppers pointing to wool will count items passing through them |
| `hopperCountersUnlimitedSpeed` | `false` | creative, kisde | Wool counter hoppers transfer without normal cooldown. |
| `hopperNoItemCost` | `false` | creative, survival, kisde | Wool above a hopper lets it supply items without consuming them. |
| `huskSpawningInTemples` | `false` | feature, experimental | Husks spawn inside Desert Temples |
| `ignoreEntityWhenPlacing` | `false` | creative | Allows placing blocks inside entities in any gamemode |
| `instantDrinkPotion` | `false` | feature, creative | Potions are consumed instantly |
| `instantFallingFlag` | `false` | creative | Sets BlockFalling.fallInstantly to true, making falling blocks fall instantly |
| `instantScheduling` | `false` | creative | Executes 0-delay scheduled block ticks immediately |
| `observersDoNonUpdate` | `false` | creative | Observers do not cause block updates when pulsing |
| `opPlayerNoCheat` | `false` | commands, kisde | Blocks OP players from using gamemode, tp, teleport, give, setblock and summon |
| `oreUpdateSuppressor` | `false` | creative | Emerald ore receiving a block update throws a StackOverflowError, simulating an update suppressor |
| `playerSit` | `false` | creative, kisde | Sit after three quick sneaks while on the ground. |
| `playerSkullsByChargedCreeper` | `false` | feature, survival | Players killed by charged creepers drop their skull |
| `portalSuffocationFix` | `false` | bugfix | Prevents suffocation when teleporting through Nether portals |
| `pushLimit` | `12` | creative | Customizable piston push limit |
| `quasiConnectivity` | `true` | creative | Pistons, droppers and dispensers react if block above them is powered |
| `railPowerLimit` | `9` | creative | Customizable powered rail power range |
| `removeFakePlayerSkins` | `false` | feature | Removes skins from fake players to avoid Mojang API lookups |
| `removeTNTVelocity` | `false` | creative, tnt | Removes all initial velocity from primed TNT |
| `renewableDragonEggs` | `false` | experimental, feature | Respawned Ender Dragons drop a new Dragon Egg on death |
| `renewableElderGuardians` | `false` | experimental, feature | Guardians struck by lightning turn into Elder Guardians |
| `renewablePackedIce` | `false` | experimental, survival | Falling anvils crush stacked ice blocks into packed ice |
| `scoreboardStats` | `false` | commands, survival | Enables /sb command to display scoreboard statistics |
| `shulkerSpawningInEndCities` | `false` | feature, experimental | Shulkers can respawn inside End Cities |
| `signComparatorOutput` | `false` | creative, vastech | Signs with a number 0-15 on the first line emit comparator signal strength |
| `silverFishDropGravel` | `false` | experimental, survival | Silverfish drop a gravel item when breaking out of a block |
| `sleepingThreshold` | `100` | survival | Percentage of players required to sleep to skip the night |
| `spectatorsDontLoadChunks` | `false` | creative, experimental | Spectators do not load or generate chunks |
| `stackableEmptyShulkerBoxes` | `false` | survival, feature | Empty shulker boxes can stack when dropped or broken |
| `structureBlockLimit` | `32` | creative | Customizable structure block size limit |
| `summonNaturalLightning` | `false` | creative | Allows summoning natural lightning bolts with /summon lightning_bolt |
| `tickingAreas` | `false` | commands, creative, experimental | Enables /tickingarea command to keep chunks loaded |
| `tickVillages` | `true` | creative, vastech | Enables village and village siege ticking |
| `tileTickLimit` | `65536` | survival, creative | Customizable scheduled tile tick limit per tick |
| `TNTdoesNotPrime` | `false` | creative, tnt, vastech | Prevents existing TNT from priming on redstone neighbor updates |
| `TNTDoNotUpdate` | `false` | creative, tnt | TNT doesn't update when placed against a power source |
| `tntFuseLength` | `80` | creative, tnt | Customizable TNT fuse length in ticks |
| `tntPrimerMomentumRemoved` | `false` | creative, tnt | Removes random TNT momentum when primed |
| `totallyNoBlockUpdates` | `false` | experimental, creative, vastech | Suppresses block neighbor, observer and comparator notifications |
| `updateSuppressionCrashFix` | `false` | bugfix | Prevents StackOverflowError update suppressors from crashing the game |
| `worldEdit` | `false` | commands, creative | Enables WorldEdit commands (//wand, //set, //copy, //paste, //undo, etc.) in singleplayer |
| `worldEditItemFrameFix` | `false` | creative, bugfix, kisde | Preserves item frame attachments when WorldEdit copies or moves entities. |
| `xpNoCooldown` | `false` | creative | Players absorb XP instantly, without delay |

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
