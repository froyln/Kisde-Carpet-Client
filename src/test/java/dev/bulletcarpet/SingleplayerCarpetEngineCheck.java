package dev.bulletcarpet;

import dev.bulletcarpet.singleplayer.helpers.CarefulDropHelper;
import dev.bulletcarpet.singleplayer.helpers.HopperCounter;
import dev.bulletcarpet.singleplayer.helpers.PlayerSitHelper;
import dev.bulletcarpet.singleplayer.helpers.SupplierCounter;
import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.CarpetConfigFile;
import dev.bulletcarpet.singleplayer.rules.ParsedRule;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import dev.bulletcarpet.singleplayer.worldedit.WorldEditBridge;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public final class SingleplayerCarpetEngineCheck {
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) throws Exception {
        // 1. Registry & defaults
        check(SingleplayerCarpetSettings.getAllRules().size() >= 100, "Expected at least 100 registered rules, got " + SingleplayerCarpetSettings.getAllRules().size());
        check(SingleplayerCarpetSettings.hasRule("commandDig-All"), "commandDig-All must be registered");
        check(SingleplayerCarpetSettings.hasRule("commandLifeTime"), "commandLifeTime must be registered");
        check(SingleplayerCarpetSettings.hasRule("ctrlQCraftingFix"), "ctrlQCraftingFix must be registered");
        check(SingleplayerCarpetSettings.hasRule("renewableDragonEggs"), "renewableDragonEggs must be registered");
        check(SingleplayerCarpetSettings.hasRule("shulkerSpawningInEndCities"), "shulkerSpawningInEndCities must be registered");
        check(SingleplayerCarpetSettings.hasRule("worldEdit"), "worldEdit must be registered");
        check(SingleplayerCarpetSettings.hasRule("worldEditItemFrameFix"), "worldEditItemFrameFix must be registered");
        check(WorldEditBridge.worldEditPresent, "Bundled WorldEdit 6.1 core must be present on classpath");
        check(!WorldEditBridge.worldEditEnabled(), "WorldEdit must be disabled when worldEdit rule is false");
        check(SingleplayerCarpetSettings.set("worldEdit", "true"), "Enabling worldEdit rule should succeed");
        check(WorldEditBridge.worldEditEnabled(), "WorldEdit must report enabled when worldEdit rule is true");
        SingleplayerCarpetSettings.resetToVanilla();
        check(SingleplayerCarpetSettings.commandTick, "commandTick default must be true");
        check(SingleplayerCarpetSettings.freezeBlockEventsOnTickFreeze, "freezeBlockEventsOnTickFreeze default must be true");
        check(SingleplayerCarpetSettings.quasiConnectivity, "quasiConnectivity default must be true");
        check(SingleplayerCarpetSettings.commandDistance, "commandDistance default must be true");
        check(SingleplayerCarpetSettings.commandPing, "commandPing default must be true");
        check(!SingleplayerCarpetSettings.creativeNoClip, "creativeNoClip default must be false");
        check(!SingleplayerCarpetSettings.flippinCactus, "flippinCactus default must be false");
        check(SingleplayerCarpetSettings.hasRule("bedSetSpawn"), "bedSetSpawn must be registered");
        check(SingleplayerCarpetSettings.hasRule("BEDSETSPAWN"), "Rule lookup must be case-insensitive");
        check(!SingleplayerCarpetSettings.bedSetSpawn, "bedSetSpawn default must be false");
        check(SingleplayerCarpetSettings.endGatewayCooldown, "endGatewayCooldown default must be true");
        check("false".equals(SingleplayerCarpetSettings.commandGM), "commandGM default must be false");
        check("off".equals(SingleplayerCarpetSettings.hopperCounters), "hopperCounters default must be off");
        check(SingleplayerCarpetSettings.pushLimit == 12, "pushLimit default must be 12");
        check(SingleplayerCarpetSettings.railPowerLimit == 9, "railPowerLimit default must be 9");
        check(SingleplayerCarpetSettings.fillLimit == 32768, "fillLimit default must be 32768");
        check(SingleplayerCarpetSettings.fillUpdates, "fillUpdates default must be true");
        check(SingleplayerCarpetSettings.tickVillages, "tickVillages default must be true");

        // 2. Category filtering
        List<ParsedRule> kisdeRules = SingleplayerCarpetSettings.findByCategory("kisde");
        check(kisdeRules.size() >= 15, "Expected at least 15 KISDE category rules, got " + kisdeRules.size());
        List<ParsedRule> cmdRules = SingleplayerCarpetSettings.findByCategory("commands");
        check(cmdRules.size() >= 4, "Expected at least 4 COMMANDS category rules");

        // 3. Validation & setting
        check(SingleplayerCarpetSettings.set("bedSetSpawn", "true"), "Valid boolean should succeed");
        check(SingleplayerCarpetSettings.bedSetSpawn, "bedSetSpawn field should update");
        check(!SingleplayerCarpetSettings.set("bedSetSpawn", "maybe"), "Invalid boolean should fail");
        check(SingleplayerCarpetSettings.set("commandGM", "ops"), "Valid command perm 'ops' should succeed");
        check("ops".equals(SingleplayerCarpetSettings.commandGM), "commandGM should be 'ops'");
        check(SingleplayerCarpetSettings.set("commandGM", "2"), "Valid command perm '2' should succeed");
        check(!SingleplayerCarpetSettings.set("commandGM", "5"), "Invalid command perm '5' should fail");
        check(SingleplayerCarpetSettings.set("hopperCounters", "wool"), "hopperCounters wool should succeed");
        check(!SingleplayerCarpetSettings.set("hopperCounters", "invalid"), "hopperCounters invalid should fail");
        check(SingleplayerCarpetSettings.set("pushLimit", "64"), "Non-strict custom int pushLimit=64 should succeed");
        check(SingleplayerCarpetSettings.pushLimit == 64, "pushLimit should be 64");
        check(!SingleplayerCarpetSettings.set("pushLimit", "-1"), "Negative pushLimit should fail");
        check(SingleplayerCarpetSettings.set("railPowerLimit", "20"), "Non-strict railPowerLimit=20 should succeed");
        check(!SingleplayerCarpetSettings.set("railPowerLimit", "0"), "Zero railPowerLimit should fail");
        check(SingleplayerCarpetSettings.set("fillLimit", "500000"), "Non-strict fillLimit=500000 should succeed");
        check(!SingleplayerCarpetSettings.set("fillLimit", "0"), "Zero fillLimit should fail");

        // 3b. CarefulDrop subscription & Hopper/Supplier counter registries
        UUID playerId = UUID.randomUUID();
        check(!CarefulDropHelper.isSubscribed(playerId), "Initially unsubscribed");
        check(CarefulDropHelper.toggleSubscription(playerId), "First toggle should subscribe");
        check(CarefulDropHelper.isSubscribed(playerId), "Should now be subscribed");
        check(!CarefulDropHelper.toggleSubscription(playerId), "Second toggle should unsubscribe");
        CarefulDropHelper.toggleSubscription(playerId);
        CarefulDropHelper.clear();
        check(!CarefulDropHelper.isSubscribed(playerId), "Clear must remove subscriptions");
        check(HopperCounter.COUNTERS.size() == 18, "HopperCounter must have 16 colors + cactus + all");
        check(SupplierCounter.COUNTERS.size() == 16, "SupplierCounter must have 16 wool colors");

        // 3c. TickSpeedHelper rate, freeze, step, warp, and reset
        TickSpeedHelper.reset();
        check(TickSpeedHelper.mspt == 50L && TickSpeedHelper.processEntities && !TickSpeedHelper.isPaused, "TickSpeed default state");
        TickSpeedHelper.setTickRate(40.0F);
        check(TickSpeedHelper.mspt == 25L, "40 TPS should be 25 mspt");
        check(TickSpeedHelper.toggleFreeze(), "toggleFreeze should pause");
        check(!TickSpeedHelper.processEntities, "frozen should stop entity processing");
        TickSpeedHelper.step(2);
        check(TickSpeedHelper.processEntities, "step should enable entity processing");
        TickSpeedHelper.onTickEnd();
        check(TickSpeedHelper.processEntities, "after 1 of 2 step ticks, still processing");
        TickSpeedHelper.onTickEnd();
        check(!TickSpeedHelper.processEntities, "after 2 of 2 step ticks, frozen again");
        TickSpeedHelper.startWarp(3L, null);
        check(TickSpeedHelper.isWarping() && TickSpeedHelper.processEntities, "warp should unfreeze and set warping");
        TickSpeedHelper.onTickEnd();
        TickSpeedHelper.onTickEnd();
        TickSpeedHelper.onTickEnd();
        check(!TickSpeedHelper.isWarping(), "warp should finish after 3 ticks");
        TickSpeedHelper.reset();
        check(TickSpeedHelper.mspt == 50L && !TickSpeedHelper.isPaused && !TickSpeedHelper.isWarping(), "reset restores defaults");

        // 4. carpet.conf persistence, unknown-line preservation, removeDefault, and multi-save isolation
        Path tempDir = Files.createTempDirectory("kisde-sp-carpet-test");
        try {
            Path saveA = tempDir.resolve("saveA").resolve("carpet.conf");
            Path saveB = tempDir.resolve("saveB").resolve("carpet.conf");
            Files.createDirectories(saveA.getParent());
            Files.write(saveA, java.util.Arrays.asList(
                    "# Dedicated server rule preserved",
                    "unknownFutureRule 42",
                    "bedSetSpawn true",
                    "endGatewayCooldown false"
            ), StandardCharsets.UTF_8);

            SingleplayerCarpetSettings.loadFromConf(saveA);
            check(SingleplayerCarpetSettings.bedSetSpawn, "saveA should enable bedSetSpawn");
            check(!SingleplayerCarpetSettings.endGatewayCooldown, "saveA should disable endGatewayCooldown");
            check(!SingleplayerCarpetSettings.isLocked(), "saveA should not be locked");

            check(SingleplayerCarpetSettings.setDefault("creativeOneHitKill", "true"), "setDefault should succeed");
            check(SingleplayerCarpetSettings.creativeOneHitKill, "creativeOneHitKill should be enabled");

            List<String> written = Files.readAllLines(saveA, StandardCharsets.UTF_8);
            check(written.contains("unknownFutureRule 42"), "Unknown rules in carpet.conf must be preserved");
            check(written.contains("creativeOneHitKill true"), "New default must be written");

            check(SingleplayerCarpetSettings.removeDefault("bedSetSpawn"), "removeDefault should succeed");
            check(!SingleplayerCarpetSettings.bedSetSpawn, "bedSetSpawn should reset to default");
            written = Files.readAllLines(saveA, StandardCharsets.UTF_8);
            check(!written.contains("bedSetSpawn true"), "Removed default must be deleted from carpet.conf");
            check(written.contains("unknownFutureRule 42"), "Unknown rule must still be preserved after removeDefault");

            // 5. Locked carpet.conf
            Files.createDirectories(saveB.getParent());
            Files.write(saveB, java.util.Arrays.asList("locked", "playerSit true"), StandardCharsets.UTF_8);
            SingleplayerCarpetSettings.loadFromConf(saveB);
            check(SingleplayerCarpetSettings.isLocked(), "saveB should be locked");
            check(SingleplayerCarpetSettings.playerSit, "saveB should apply playerSit");
            check(!SingleplayerCarpetSettings.creativeOneHitKill, "saveB must not leak saveA settings");
            boolean lockThrew = false;
            try {
                SingleplayerCarpetSettings.setDefault("bedSetSpawn", "true");
            } catch (java.io.IOException expected) {
                lockThrew = true;
            }
            check(lockThrew, "Locked carpet.conf must reject setDefault");

            // 6. Reset & clear on server stop
            SingleplayerCarpetSettings.resetAndClear();
            check(!SingleplayerCarpetSettings.playerSit, "resetAndClear must restore defaults");
            check(!SingleplayerCarpetSettings.isLocked(), "resetAndClear must clear locked state");
            check(SingleplayerCarpetSettings.getActiveConfFile() == null, "resetAndClear must clear active conf");

            // 7. PlayerSitHelper sneak timing logic
            PlayerSitHelper.Sneaks sneaks = new PlayerSitHelper.Sneaks();
            check(!sneaks.start(1000L, true), "1st sneak should not sit");
            check(!sneaks.start(1100L, true), "2nd sneak should not sit");
            check(sneaks.start(1250L, true), "3rd sneak within 300ms should trigger sit");
            check(!sneaks.start(1300L, false), "Airborne sneak should reset count");
            check(!sneaks.start(1400L, true), "After air reset, 1st sneak should not sit");

            // 8. CarpetConfigFile read on missing file returns empty
            CarpetConfigFile.ConfData missing = CarpetConfigFile.read(tempDir.resolve("nonexistent.conf"));
            check(missing.rules.isEmpty() && !missing.locked, "Missing conf should be empty and unlocked");
        } finally {
            SingleplayerCarpetSettings.resetAndClear();
        }
        System.out.println("SingleplayerCarpetEngineCheck passed.");
        System.exit(0);
    }
}
