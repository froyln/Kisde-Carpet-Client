package dev.bulletcarpet.singleplayer;

import dev.bulletcarpet.singleplayer.commands.CommandAutosave;
import dev.bulletcarpet.singleplayer.commands.CommandBlockInfo;
import dev.bulletcarpet.singleplayer.commands.CommandCameraMode;
import dev.bulletcarpet.singleplayer.commands.CommandCarpet;
import dev.bulletcarpet.singleplayer.commands.CommandChunk;
import dev.bulletcarpet.singleplayer.commands.CommandCluster;
import dev.bulletcarpet.singleplayer.commands.CommandColon;
import dev.bulletcarpet.singleplayer.commands.CommandControlPlayer;
import dev.bulletcarpet.singleplayer.commands.CommandCounter;
import dev.bulletcarpet.singleplayer.commands.CommandDebugCarpet;
import dev.bulletcarpet.singleplayer.commands.CommandDebugLogger;
import dev.bulletcarpet.singleplayer.commands.CommandDigAll;
import dev.bulletcarpet.singleplayer.commands.CommandDistance;
import dev.bulletcarpet.singleplayer.commands.CommandEnderchest;
import dev.bulletcarpet.singleplayer.commands.CommandEntityInfo;
import dev.bulletcarpet.singleplayer.commands.CommandFeel;
import dev.bulletcarpet.singleplayer.commands.CommandFillBiome;
import dev.bulletcarpet.singleplayer.commands.CommandGM;
import dev.bulletcarpet.singleplayer.commands.CommandGolem;
import dev.bulletcarpet.singleplayer.commands.CommandGrow;
import dev.bulletcarpet.singleplayer.commands.CommandHat;
import dev.bulletcarpet.singleplayer.commands.CommandInventory;
import dev.bulletcarpet.singleplayer.commands.CommandLagSpike;
import dev.bulletcarpet.singleplayer.commands.CommandLazyChunkBehavior;
import dev.bulletcarpet.singleplayer.commands.CommandLifeTime;
import dev.bulletcarpet.singleplayer.commands.CommandLight;
import dev.bulletcarpet.singleplayer.commands.CommandLoadedChunks;
import dev.bulletcarpet.singleplayer.commands.CommandLog;
import dev.bulletcarpet.singleplayer.commands.CommandMore;
import dev.bulletcarpet.singleplayer.commands.CommandPalette;
import dev.bulletcarpet.singleplayer.commands.CommandPerimeterInfo;
import dev.bulletcarpet.singleplayer.commands.CommandPing;
import dev.bulletcarpet.singleplayer.commands.CommandPlayer;
import dev.bulletcarpet.singleplayer.commands.CommandProfile;
import dev.bulletcarpet.singleplayer.commands.CommandRNG;
import dev.bulletcarpet.singleplayer.commands.CommandRemoveEntity;
import dev.bulletcarpet.singleplayer.commands.CommandRepopulate;
import dev.bulletcarpet.singleplayer.commands.CommandScoreboardPublic;
import dev.bulletcarpet.singleplayer.commands.CommandScoreboardStats;
import dev.bulletcarpet.singleplayer.commands.CommandSpawn;
import dev.bulletcarpet.singleplayer.commands.CommandStructure;
import dev.bulletcarpet.singleplayer.commands.CommandSubscribe;
import dev.bulletcarpet.singleplayer.commands.CommandSupplierCounter;
import dev.bulletcarpet.singleplayer.commands.CommandTNT;
import dev.bulletcarpet.singleplayer.commands.CommandTick;
import dev.bulletcarpet.singleplayer.commands.CommandTickingArea;
import dev.bulletcarpet.singleplayer.commands.CommandTicktimes;
import dev.bulletcarpet.singleplayer.commands.CommandUnload;
import dev.bulletcarpet.singleplayer.commands.CommandUnload13;
import dev.bulletcarpet.singleplayer.commands.CommandVillage;
import dev.bulletcarpet.singleplayer.commands.CommandWaypoint;
import dev.bulletcarpet.singleplayer.commands.CommandZetBlock;
import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.fakeplayer.PlayerControlHelper;
import dev.bulletcarpet.singleplayer.helpers.BetterDispenserHelper;
import dev.bulletcarpet.singleplayer.helpers.CarefulDropHelper;
import dev.bulletcarpet.singleplayer.helpers.HopperCounter;
import dev.bulletcarpet.singleplayer.helpers.LifeTimeTrackerHelper;
import dev.bulletcarpet.singleplayer.helpers.PlayerSitHelper;
import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.helpers.SupplierCounter;
import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import dev.bulletcarpet.singleplayer.worldedit.WorldEditBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandRegistry;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.GameMode;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SingleplayerCarpetServer {
    private static final Logger LOGGER = LogManager.getLogger("Kisde-Carpet");
    private static volatile IntegratedServer activeServer;
    private static boolean pendingReloadFakePlayers = false;

    private SingleplayerCarpetServer() {
    }

    public static void onServerStarted(IntegratedServer server) {
        activeServer = server;
        Path confFile = server.getWorldStorageSource()
                .getFile(server.getWorldSaveName(), "carpet.conf").toPath();
        try {
            SingleplayerCarpetSettings.loadFromConf(confFile);
        } catch (IOException e) {
            LOGGER.error("Failed to load singleplayer carpet.conf from {}", confFile, e);
        }
        SingleplayerCarpetSettings.applyInstantScheduling(SingleplayerCarpetSettings.instantScheduling);
        if (server.getCommandHandler() instanceof CommandRegistry) {
            CommandRegistry handler = (CommandRegistry) server.getCommandHandler();
            handler.register(new CommandAutosave());
            handler.register(new CommandBlockInfo());
            handler.register(new CommandCameraMode("c", GameMode.SPECTATOR, true));
            handler.register(new CommandCameraMode("s", GameMode.SURVIVAL, false));
            handler.register(new CommandCarpet());
            handler.register(new CommandChunk());
            handler.register(new CommandCluster());
            handler.register(new CommandColon());
            handler.register(new CommandControlPlayer());
            handler.register(new CommandCounter());
            handler.register(new CommandDebugCarpet());
            handler.register(new CommandDebugLogger());
            handler.register(new CommandDigAll());
            handler.register(new CommandDistance());
            handler.register(new CommandEnderchest());
            handler.register(new CommandEntityInfo());
            handler.register(new CommandFeel());
            handler.register(new CommandFillBiome());
            handler.register(new CommandGM("gmc", GameMode.CREATIVE));
            handler.register(new CommandGM("gms", GameMode.SURVIVAL));
            handler.register(new CommandGM("gma", GameMode.ADVENTURE));
            handler.register(new CommandGM("gmsp", GameMode.SPECTATOR));
            handler.register(new CommandGolem());
            handler.register(new CommandGrow());
            handler.register(new CommandHat());
            handler.register(new CommandInventory());
            handler.register(new CommandLagSpike());
            handler.register(new CommandLazyChunkBehavior());
            handler.register(new CommandLifeTime());
            handler.register(new CommandLight());
            handler.register(new CommandLoadedChunks());
            handler.register(new CommandLog());
            handler.register(new CommandMore());
            handler.register(new CommandPalette());
            handler.register(new CommandPerimeterInfo());
            handler.register(new CommandPing());
            handler.register(new CommandPlayer());
            handler.register(new CommandProfile());
            handler.register(new CommandRNG());
            handler.register(new CommandRemoveEntity());
            handler.register(new CommandRepopulate());
            handler.register(new CommandScoreboardPublic());
            handler.register(new CommandScoreboardStats());
            handler.register(new CommandSpawn());
            handler.register(new CommandStructure());
            handler.register(new CommandSubscribe());
            handler.register(new CommandSupplierCounter());
            handler.register(new CommandTNT());
            handler.register(new CommandTick());
            handler.register(new CommandTickingArea());
            handler.register(new CommandTicktimes());
            handler.register(new CommandUnload());
            handler.register(new CommandUnload13());
            handler.register(new CommandVillage());
            handler.register(new CommandWaypoint());
            handler.register(new CommandZetBlock());
        }
        WorldEditBridge.onServerLoaded(server);
        BetterDispenserHelper.register();
        pendingReloadFakePlayers = SingleplayerCarpetSettings.reloadFakePlayers;
    }

    public static void onServerTick(IntegratedServer server) {
        if (activeServer != server) {
            return;
        }
        if (pendingReloadFakePlayers && server.getPlayerManager() != null && !server.getPlayerManager().getAll().isEmpty()) {
            pendingReloadFakePlayers = false;
            loadSavedFakePlayers(server);
        }
        WorldEditBridge.onStartTick();
        PlayerSitHelper.tick(server);
        CommandLog.tick(server);
        CommandTickingArea.tick(server);
        TickSpeedHelper.onTickEnd();
    }

    public static void onServerStopping(IntegratedServer server) {
        if (activeServer != server) {
            return;
        }
        saveFakePlayers(server);
        pendingReloadFakePlayers = false;
        WorldEditBridge.onServerStopping();
        PlayerControlHelper.stopAll();
        PlayerSitHelper.clear();
        CarefulDropHelper.clear();
        HopperCounter.clearAll();
        SupplierCounter.clearAll();
        TickSpeedHelper.reset();
        LifeTimeTrackerHelper.clear();
        CommandWaypoint.clear();
        CommandCameraMode.clear();
        CommandLog.clear();
        CommandTickingArea.clear();
        CommandLazyChunkBehavior.clear();
        SingleplayerMixinState.PISTON_DUPE_FIX_LOCATIONS.clear();
        SingleplayerCarpetSettings.resetAndClear();
        activeServer = null;
    }

    private static void saveFakePlayers(IntegratedServer server) {
        File botFile = server.getWorldStorageSource().getFile(server.getWorldSaveName(), "bot.conf");
        if (!SingleplayerCarpetSettings.reloadFakePlayers) {
            if (botFile.exists()) {
                botFile.delete();
            }
            return;
        }
        List<String> lines = new ArrayList<>();
        if (server.getPlayerManager() != null) {
            for (ServerPlayerEntity p : server.getPlayerManager().getAll()) {
                if (p instanceof EntityPlayerMPFake) {
                    lines.add(EntityPlayerMPFake.getInfo(p));
                }
            }
        }
        try (FileWriter fw = new FileWriter(botFile)) {
            for (String line : lines) {
                fw.write(line + "\n");
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to write bot.conf", e);
        }
    }

    private static void loadSavedFakePlayers(IntegratedServer server) {
        File botFile = server.getWorldStorageSource().getFile(server.getWorldSaveName(), "bot.conf");
        if (!botFile.isFile()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(botFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    EntityPlayerMPFake.create(line, server);
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to reload fake players from bot.conf", e);
        }
    }

    public static MinecraftServer getActiveServer() {
        return activeServer;
    }

    public static boolean isActiveFor(MinecraftServer server) {
        return server != null && server == activeServer;
    }

    public static boolean isActiveForClient() {
        if (activeServer == null) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.isSingleplayer() && mc.getServer() == activeServer;
    }
}
