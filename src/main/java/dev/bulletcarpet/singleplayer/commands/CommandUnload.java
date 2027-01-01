package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;

public class CommandUnload extends AbstractCommand {
    @Override
    public String getName() {
        return "unload";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/unload [verbose]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandUnload;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandUnload) {
            throw new CommandException("/unload is disabled (/carpet commandUnload true)");
        }
        ServerWorld world = (ServerWorld) sender.getCommandSourceWorld();
        int before = world.getChunkSource().size();
        world.getChunkSource().tick();
        int after = world.getChunkSource().size();
        sender.sendMessage(new LiteralText(String.format(
                "Dimension %d chunks: %d loaded (%d unloaded this pass)",
                world.dimension.getType().getId(), after, Math.max(0, before - after))));
    }
}
