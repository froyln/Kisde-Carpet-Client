package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;

public class CommandGolem extends AbstractCommand {
    @Override
    public String getName() {
        return "golem";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/golem";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.golemCounter;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.golemCounter) {
            throw new CommandException("/golem is disabled (/carpet golemCounter true)");
        }
        ServerWorld world = (ServerWorld) sender.getCommandSourceWorld();
        int count = world.getEntities(IronGolemEntity.class, g -> true).size();
        sender.sendMessage(new LiteralText(String.format(
                "Loaded Iron Golems in dim %d: %d (villages=%d)",
                world.dimension.getType().getId(), count,
                world.getVillages().getVillages().size())));
    }
}
