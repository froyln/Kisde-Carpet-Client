package dev.bulletcarpet.singleplayer;

import dev.bulletcarpet.singleplayer.commands.CommandAutosave;
import dev.bulletcarpet.singleplayer.commands.CommandBlockInfo;
import dev.bulletcarpet.singleplayer.commands.CommandCameraMode;
import dev.bulletcarpet.singleplayer.commands.CommandCarpet;
import dev.bulletcarpet.singleplayer.commands.CommandCounter;
import dev.bulletcarpet.singleplayer.commands.CommandDigAll;
import dev.bulletcarpet.singleplayer.commands.CommandDistance;
import dev.bulletcarpet.singleplayer.commands.CommandEnderchest;
import dev.bulletcarpet.singleplayer.commands.CommandEntityInfo;
import dev.bulletcarpet.singleplayer.commands.CommandFillBiome;
import dev.bulletcarpet.singleplayer.commands.CommandGM;
import dev.bulletcarpet.singleplayer.commands.CommandGrow;
import dev.bulletcarpet.singleplayer.commands.CommandHat;
import dev.bulletcarpet.singleplayer.commands.CommandLifeTime;
import dev.bulletcarpet.singleplayer.commands.CommandLoadedChunks;
import dev.bulletcarpet.singleplayer.commands.CommandMore;
import dev.bulletcarpet.singleplayer.commands.CommandPerimeterInfo;
import dev.bulletcarpet.singleplayer.commands.CommandPing;
import dev.bulletcarpet.singleplayer.commands.CommandPlayer;
import dev.bulletcarpet.singleplayer.commands.CommandRemoveEntity;
import dev.bulletcarpet.singleplayer.commands.CommandSpawn;
import dev.bulletcarpet.singleplayer.commands.CommandSubscribe;
import dev.bulletcarpet.singleplayer.commands.CommandSupplierCounter;
import dev.bulletcarpet.singleplayer.commands.CommandTick;
import dev.bulletcarpet.singleplayer.commands.CommandTicktimes;
import dev.bulletcarpet.singleplayer.commands.CommandUnload;
import dev.bulletcarpet.singleplayer.commands.CommandWaypoint;
import dev.bulletcarpet.singleplayer.helpers.CarefulDropHelper;
import dev.bulletcarpet.singleplayer.helpers.HopperCounter;
import dev.bulletcarpet.singleplayer.helpers.LifeTimeTrackerHelper;
import dev.bulletcarpet.singleplayer.helpers.PlayerSitHelper;
import dev.bulletcarpet.singleplayer.helpers.SupplierCounter;
import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import dev.bulletcarpet.singleplayer.worldedit.WorldEditBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.world.GameType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Path;

public final class SingleplayerCarpetServer {
    private static final Logger LOGGER = LogManager.getLogger("Kisde-Carpet");
    private static volatile IntegratedServer activeServer;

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
        if (server.getCommandManager() instanceof CommandHandler) {
            CommandHandler handler = (CommandHandler) server.getCommandManager();
            handler.registerCommand(new CommandCarpet());
            handler.registerCommand(new CommandGM("gmc", GameType.CREATIVE));
            handler.registerCommand(new CommandGM("gms", GameType.SURVIVAL));
            handler.registerCommand(new CommandGM("gma", GameType.ADVENTURE));
            handler.registerCommand(new CommandGM("gmsp", GameType.SPECTATOR));
            handler.registerCommand(new CommandHat());
            handler.registerCommand(new CommandMore());
            handler.registerCommand(new CommandCounter());
            handler.registerCommand(new CommandSupplierCounter());
            handler.registerCommand(new CommandSubscribe());
            handler.registerCommand(new CommandTick());
            handler.registerCommand(new CommandDistance());
            handler.registerCommand(new CommandPing());
            handler.registerCommand(new CommandCameraMode("c", GameType.SPECTATOR, true));
            handler.registerCommand(new CommandCameraMode("s", GameType.SURVIVAL, false));
            handler.registerCommand(new CommandBlockInfo());
            handler.registerCommand(new CommandEntityInfo());
            handler.registerCommand(new CommandLoadedChunks());
            handler.registerCommand(new CommandAutosave());
            handler.registerCommand(new CommandTicktimes());
            handler.registerCommand(new CommandFillBiome());
            handler.registerCommand(new CommandGrow());
            handler.registerCommand(new CommandEnderchest());
            handler.registerCommand(new CommandWaypoint());
            handler.registerCommand(new CommandSpawn());
            handler.registerCommand(new CommandLifeTime());
            handler.registerCommand(new CommandUnload());
            handler.registerCommand(new CommandPerimeterInfo());
            handler.registerCommand(new CommandRemoveEntity());
            handler.registerCommand(new CommandDigAll());
            handler.registerCommand(new CommandPlayer());
        }
        WorldEditBridge.onServerLoaded(server);
    }

    public static void onServerTick(IntegratedServer server) {
        if (activeServer != server) {
            return;
        }
        WorldEditBridge.onStartTick();
        PlayerSitHelper.tick(server);
        TickSpeedHelper.onTickEnd();
    }

    public static void onServerStopping(IntegratedServer server) {
        if (activeServer != server) {
            return;
        }
        WorldEditBridge.onServerStopping();
        PlayerSitHelper.clear();
        CarefulDropHelper.clear();
        HopperCounter.clearAll();
        SupplierCounter.clearAll();
        TickSpeedHelper.reset();
        LifeTimeTrackerHelper.clear();
        CommandWaypoint.clear();
        CommandCameraMode.clear();
        SingleplayerCarpetSettings.resetAndClear();
        activeServer = null;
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
