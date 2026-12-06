package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.village.Village;
import net.minecraft.world.WorldServer;

import java.util.List;

public class CommandVillage extends CommandBase {
    @Override
    public String getName() {
        return "village";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/village [list]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandVillage;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandVillage) {
            throw new CommandException("/village is disabled (/carpet commandVillage true)");
        }
        WorldServer world = (WorldServer) sender.getEntityWorld();
        List<Village> villages = world.getVillageCollection().getVillageList();
        if (villages.isEmpty()) {
            sender.sendMessage(new TextComponentString("No villages in current dimension."));
            return;
        }
        sender.sendMessage(new TextComponentString("Villages (" + villages.size() + "):"));
        int idx = 1;
        for (Village v : villages) {
            BlockPos c = v.getCenter();
            sender.sendMessage(new TextComponentString(String.format(
                    " #%d center=(%d, %d, %d) r=%d doors=%d villagers=%d",
                    idx++, c.getX(), c.getY(), c.getZ(),
                    v.getVillageRadius(), v.getNumVillageDoors(), v.getNumVillagers())));
        }
    }
}
