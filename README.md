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
- **100 built-in rules**: Includes Kisde-Carpet rules (`bedSetSpawn`, `creativeOneHitKill`, `creativeOneHitKillArea`, `creativeNoClipNoPortals`, `creativeNoClipNoEntityCollision`, `creativeOpenContainerForcibly`, `blockPlacementIgnoreEntity`, `playerSit`, `endGatewayCooldown`, `disableAnvilXpLimit`, `disableEnchantmentCap`, `hopperCountersUnlimitedSpeed`, `hopperNoItemCost`, `carefulDrop`, `opPlayerNoCheat`, `commandGM`, `commandHat`, `commandMore`, `commandLifeTime`, `commandDig-All`, `worldEditItemFrameFix`), VasTech rules (`TNTdoesNotPrime`, `disableLightUpdates`, `tickVillages`, `freezeBlockEventsOnTickFreeze`, `totallyNoBlockUpdates`, `disableUpdateSuppressionLogging`, `signComparatorOutput`), and core Carpet 1.12.2 rules (`hopperCounters`, `creativeNoClip`, `flippinCactus`, `quasiConnectivity`, `pushLimit`, `railPowerLimit`, `fillLimit`, `fillUpdates`, `tntFuseLength`, `explosionNoBlockDamage`, `xpNoCooldown`, `combineXPOrbs`, `ctrlQCraftingFix`, `carefulBreak`, `stackableEmptyShulkerBoxes`, `renewableDragonEggs`, `shulkerSpawningInEndCities`, `huskSpawningInTemples`, and more).
- **30 native commands**: `/carpet`, `/tick` (`rate`, `freeze`, `step`, `warp`, `status`), `/counter`, `/scounter`, `/subscribe` (`carefulDrop`, `carefulBreak`), `/gmc`, `/gms`, `/gma`, `/gmsp`, `/c`, `/s`, `/hat`, `/more`, `/distance`, `/ping`, `/blockinfo`, `/entityinfo`, `/loadedchunks`, `/autosave`, `/ticktimes`, `/fillbiome`, `/grow`, `/enderchest`, `/waypoint`, `/spawn`, `/lifetime`, `/unload`, `/perimeterinfo`, `/removeentity` and `/dig-all`.
- **Bundled WorldEdit 6.1**: Run `/carpet worldEdit true` (or `/carpet setDefault worldEdit true`) to enable full WorldEdit in singleplayer (`//wand`, `//pos1`, `//pos2`, `//set`, `//replace`, `//copy`, `//paste`, `//rotate`, `//flip`, `//stack`, `//move`, `//undo`, `//redo`, `//sphere`, `//cyl`, `//brush`, `//schem`, etc.), with WorldEditCUI selection rendering and `worldEditItemFrameFix` support.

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
