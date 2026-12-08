package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CommandTickingArea extends CommandBase {
    private static final class Area {
        final int dim;
        final ChunkPos pos;

        Area(int dim, ChunkPos pos) {
            this.dim = dim;
            this.pos = pos;
        }
    }

    private static final Map<String, Area> AREAS = new LinkedHashMap<>();

    public static void clear() {
        AREAS.clear();
    }

    public static boolean isTickingArea(int dim, int chunkX, int chunkZ) {
        if (!SingleplayerCarpetSettings.tickingAreas || AREAS.isEmpty()) {
            return false;
        }
        for (Area area : AREAS.values()) {
            if (area.dim == dim && area.pos.x == chunkX && area.pos.z == chunkZ) {
                return true;
            }
        }
        return false;
    }

    public static void tick(MinecraftServer server) {
        if (!SingleplayerCarpetSettings.tickingAreas || AREAS.isEmpty() || (server.getTickCounter() % 40 != 0)) {
            return;
        }
        for (Area area : AREAS.values()) {
            WorldServer ws = server.getWorld(area.dim);
            if (ws != null) {
                ws.getChunkProvider().loadChunk(area.pos.x, area.pos.z);
            }
        }
    }

    @Override
    public String getName() {
        return "tickingarea";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/tickingarea <add <name>|remove <name>|list>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.tickingAreas && super.checkPermission(server, sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.tickingAreas) {
            throw new CommandException("/tickingarea is disabled (/carpet tickingAreas true)");
        }
        if (args.length == 0 || "list".equalsIgnoreCase(args[0])) {
            if (AREAS.isEmpty()) {
                sender.sendMessage(new TextComponentString("No ticking areas configured."));
                return;
            }
            sender.sendMessage(new TextComponentString("Ticking areas:"));
            for (Map.Entry<String, Area> e : AREAS.entrySet()) {
                sender.sendMessage(new TextComponentString(String.format(
                        " - %s: dim %d chunk (%d, %d)",
                        e.getKey(), e.getValue().dim, e.getValue().pos.x, e.getValue().pos.z)));
            }
            return;
        }
        if ("add".equalsIgnoreCase(args[0]) && args.length == 2) {
            WorldServer ws = (WorldServer) sender.getEntityWorld();
            BlockPos pos = sender.getPosition();
            Area area = new Area(ws.provider.getDimensionType().getId(), new ChunkPos(pos));
            AREAS.put(args[1], area);
            ws.getChunkProvider().loadChunk(area.pos.x, area.pos.z);
            sender.sendMessage(new TextComponentString(String.format(
                    "Added ticking area %s at chunk (%d, %d)", args[1], area.pos.x, area.pos.z)));
            return;
        }
        if ("remove".equalsIgnoreCase(args[0]) && args.length == 2) {
            if (AREAS.remove(args[1]) == null) {
                throw new CommandException("Unknown ticking area: " + args[1]);
            }
            sender.sendMessage(new TextComponentString("Removed ticking area " + args[1]));
            return;
        }
        throw new WrongUsageException(getUsage(sender));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.tickingAreas) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "add", "remove", "list");
        }
        if (args.length == 2 && "remove".equalsIgnoreCase(args[0])) {
            return getListOfStringsMatchingLastWord(args, new ArrayList<>(AREAS.keySet()));
        }
        return Collections.emptyList();
    }
}
