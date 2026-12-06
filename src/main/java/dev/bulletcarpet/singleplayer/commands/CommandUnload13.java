package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

public class CommandUnload13 extends CommandBase {
    @Override
    public String getName() {
        return "unload13";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/unload13";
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
            throw new CommandException("/unload13 is disabled (/carpet commandUnload true)");
        }
        WorldServer world = (WorldServer) sender.getEntityWorld();
        int before = world.getChunkProvider().getLoadedChunkCount();
        world.getChunkProvider().tick();
        int after = world.getChunkProvider().getLoadedChunkCount();
        sender.sendMessage(new TextComponentString(String.format(
                "Unload13 dim %d: %d -> %d loaded chunks",
                world.provider.getDimensionType().getId(), before, after)));
    }
}
