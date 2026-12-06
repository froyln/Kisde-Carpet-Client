package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;

public class CommandGolem extends CommandBase {
    @Override
    public String getName() {
        return "golem";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/golem";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.golemCounter;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.golemCounter) {
            throw new CommandException("/golem is disabled (/carpet golemCounter true)");
        }
        WorldServer world = (WorldServer) sender.getEntityWorld();
        int count = world.getEntities(EntityIronGolem.class, g -> true).size();
        sender.sendMessage(new TextComponentString(String.format(
                "Loaded Iron Golems in dim %d: %d (villages=%d)",
                world.provider.getDimensionType().getId(), count,
                world.getVillageCollection().getVillageList().size())));
    }
}
