package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import java.util.LinkedHashSet;
import java.util.Set;

public class CommandLazyChunkBehavior extends AbstractCommand {
    private static final Set<String> MARKED = new LinkedHashSet<>();

    public static void clear() {
        MARKED.clear();
    }

    @Override
    public String getName() {
        return "lazychunkbehavior";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/lazychunkbehavior <add|remove|list>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandLazyChunkBehavior;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandLazyChunkBehavior) {
            throw new CommandException("/lazychunkbehavior is disabled (/carpet commandLazyChunkBehavior true)");
        }
        BlockPos pos = sender.getCommandSourceBlockPos();
        String key = (pos.getX() >> 4) + "," + (pos.getZ() >> 4);
        String action = args.length >= 1 ? args[0].toLowerCase() : "list";
        if ("add".equals(action)) {
            MARKED.add(key);
            sender.sendMessage(new LiteralText("Marked chunk (" + key + ") for lazy-chunk tracking."));
        } else if ("remove".equals(action)) {
            MARKED.remove(key);
            sender.sendMessage(new LiteralText("Unmarked chunk (" + key + ")."));
        } else {
            sender.sendMessage(new LiteralText("Marked lazy chunks: " + (MARKED.isEmpty() ? "(none)" : String.join(" ", MARKED))));
        }
    }
}
