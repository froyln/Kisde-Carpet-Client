package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

public class CommandUnload extends CommandBase {
    @Override
    public String getName() {
        return "unload";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/unload [verbose]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandUnload;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandUnload) {
            throw new CommandException("/unload is disabled (/carpet commandUnload true)");
        }
        WorldServer world = (WorldServer) sender.getEntityWorld();
        int before = world.getChunkProvider().getLoadedChunkCount();
        world.getChunkProvider().tick();
        int after = world.getChunkProvider().getLoadedChunkCount();
        sender.sendMessage(new TextComponentString(String.format(
                "Dimension %d chunks: %d loaded (%d unloaded this pass)",
                world.provider.getDimensionType().getId(), after, Math.max(0, before - after))));
    }
}
