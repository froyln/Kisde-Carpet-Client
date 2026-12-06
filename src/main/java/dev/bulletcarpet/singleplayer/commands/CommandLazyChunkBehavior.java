package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import java.util.LinkedHashSet;
import java.util.Set;

public class CommandLazyChunkBehavior extends CommandBase {
    private static final Set<String> MARKED = new LinkedHashSet<>();

    public static void clear() {
        MARKED.clear();
    }

    @Override
    public String getName() {
        return "lazychunkbehavior";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/lazychunkbehavior <add|remove|list>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandLazyChunkBehavior;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandLazyChunkBehavior) {
            throw new CommandException("/lazychunkbehavior is disabled (/carpet commandLazyChunkBehavior true)");
        }
        BlockPos pos = sender.getPosition();
        String key = (pos.getX() >> 4) + "," + (pos.getZ() >> 4);
        String action = args.length >= 1 ? args[0].toLowerCase() : "list";
        if ("add".equals(action)) {
            MARKED.add(key);
            sender.sendMessage(new TextComponentString("Marked chunk (" + key + ") for lazy-chunk tracking."));
        } else if ("remove".equals(action)) {
            MARKED.remove(key);
            sender.sendMessage(new TextComponentString("Unmarked chunk (" + key + ")."));
        } else {
            sender.sendMessage(new TextComponentString("Marked lazy chunks: " + (MARKED.isEmpty() ? "(none)" : String.join(" ", MARKED))));
        }
    }
}
