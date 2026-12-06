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
import net.minecraft.command.CommandHandler;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.GameType;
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
        Path confFile = server.getActiveAnvilConverter()
                .getFile(server.getFolderName(), "carpet.conf").toPath();
        try {
            SingleplayerCarpetSettings.loadFromConf(confFile);
        } catch (IOException e) {
            LOGGER.error("Failed to load singleplayer carpet.conf from {}", confFile, e);
        }
        SingleplayerCarpetSettings.applyInstantScheduling(SingleplayerCarpetSettings.instantScheduling);
        if (server.getCommandManager() instanceof CommandHandler) {
            CommandHandler handler = (CommandHandler) server.getCommandManager();
            handler.registerCommand(new CommandAutosave());
            handler.registerCommand(new CommandBlockInfo());
            handler.registerCommand(new CommandCameraMode("c", GameType.SPECTATOR, true));
            handler.registerCommand(new CommandCameraMode("s", GameType.SURVIVAL, false));
            handler.registerCommand(new CommandCarpet());
            handler.registerCommand(new CommandChunk());
            handler.registerCommand(new CommandCluster());
            handler.registerCommand(new CommandColon());
            handler.registerCommand(new CommandControlPlayer());
            handler.registerCommand(new CommandCounter());
            handler.registerCommand(new CommandDebugCarpet());
            handler.registerCommand(new CommandDebugLogger());
            handler.registerCommand(new CommandDigAll());
            handler.registerCommand(new CommandDistance());
            handler.registerCommand(new CommandEnderchest());
            handler.registerCommand(new CommandEntityInfo());
            handler.registerCommand(new CommandFeel());
            handler.registerCommand(new CommandFillBiome());
            handler.registerCommand(new CommandGM("gmc", GameType.CREATIVE));
            handler.registerCommand(new CommandGM("gms", GameType.SURVIVAL));
            handler.registerCommand(new CommandGM("gma", GameType.ADVENTURE));
            handler.registerCommand(new CommandGM("gmsp", GameType.SPECTATOR));
            handler.registerCommand(new CommandGolem());
            handler.registerCommand(new CommandGrow());
            handler.registerCommand(new CommandHat());
            handler.registerCommand(new CommandInventory());
            handler.registerCommand(new CommandLagSpike());
            handler.registerCommand(new CommandLazyChunkBehavior());
            handler.registerCommand(new CommandLifeTime());
            handler.registerCommand(new CommandLight());
            handler.registerCommand(new CommandLoadedChunks());
            handler.registerCommand(new CommandLog());
            handler.registerCommand(new CommandMore());
            handler.registerCommand(new CommandPalette());
            handler.registerCommand(new CommandPerimeterInfo());
            handler.registerCommand(new CommandPing());
            handler.registerCommand(new CommandPlayer());
            handler.registerCommand(new CommandProfile());
            handler.registerCommand(new CommandRNG());
            handler.registerCommand(new CommandRemoveEntity());
            handler.registerCommand(new CommandRepopulate());
            handler.registerCommand(new CommandScoreboardPublic());
            handler.registerCommand(new CommandScoreboardStats());
            handler.registerCommand(new CommandSpawn());
            handler.registerCommand(new CommandStructure());
            handler.registerCommand(new CommandSubscribe());
            handler.registerCommand(new CommandSupplierCounter());
            handler.registerCommand(new CommandTNT());
            handler.registerCommand(new CommandTick());
            handler.registerCommand(new CommandTickingArea());
            handler.registerCommand(new CommandTicktimes());
            handler.registerCommand(new CommandUnload());
            handler.registerCommand(new CommandUnload13());
            handler.registerCommand(new CommandVillage());
            handler.registerCommand(new CommandWaypoint());
            handler.registerCommand(new CommandZetBlock());
        }
        WorldEditBridge.onServerLoaded(server);
        BetterDispenserHelper.register();
        pendingReloadFakePlayers = SingleplayerCarpetSettings.reloadFakePlayers;
    }

    public static void onServerTick(IntegratedServer server) {
        if (activeServer != server) {
            return;
        }
        if (pendingReloadFakePlayers && server.getPlayerList() != null && !server.getPlayerList().getPlayers().isEmpty()) {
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
        File botFile = server.getActiveAnvilConverter().getFile(server.getFolderName(), "bot.conf");
        if (!SingleplayerCarpetSettings.reloadFakePlayers) {
            if (botFile.exists()) {
                botFile.delete();
            }
            return;
        }
        List<String> lines = new ArrayList<>();
        if (server.getPlayerList() != null) {
            for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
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
        File botFile = server.getActiveAnvilConverter().getFile(server.getFolderName(), "bot.conf");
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
        Minecraft mc = Minecraft.getMinecraft();
        return mc != null && mc.isSingleplayer() && mc.getIntegratedServer() == activeServer;
    }
}
