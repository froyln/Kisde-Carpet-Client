package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;

public class CommandUnload13 extends AbstractCommand {
    @Override
    public String getName() {
        return "unload13";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/unload13";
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
            throw new CommandException("/unload13 is disabled (/carpet commandUnload true)");
        }
        ServerWorld world = (ServerWorld) sender.getCommandSourceWorld();
        int before = world.getChunkSource().size();
        world.getChunkSource().tick();
        int after = world.getChunkSource().size();
        sender.sendMessage(new LiteralText(String.format(
                "Unload13 dim %d: %d -> %d loaded chunks",
                world.dimension.getType().getId(), before, after)));
    }
}
