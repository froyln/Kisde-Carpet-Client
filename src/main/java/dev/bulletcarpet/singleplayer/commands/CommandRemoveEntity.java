package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

import java.util.List;

public class CommandRemoveEntity extends CommandBase {
    @Override
    public String getName() {
        return "removeentity";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/removeentity <selector>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandRemoveEntity && super.checkPermission(server, sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandRemoveEntity) {
            throw new CommandException("/removeentity is disabled (/carpet commandRemoveEntity true)");
        }
        if (args.length != 1) {
            throw new WrongUsageException(getUsage(sender));
        }
        List<Entity> targets = getEntityList(server, sender, args[0]);
        int removed = 0;
        for (Entity entity : targets) {
            if (!(entity instanceof EntityPlayer)) {
                entity.setDead();
                removed++;
            }
        }
        sender.sendMessage(new TextComponentString("Removed " + removed + " non-player entities."));
    }
}
