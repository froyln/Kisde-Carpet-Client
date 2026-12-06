package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.text.TextComponentString;

public class CommandDigAll extends CommandBase {
    @Override
    public String getName() {
        return "dig-all";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/dig-all";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandDigAll;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandDigAll) {
            throw new CommandException("/dig-all is disabled (/carpet commandDig-All true)");
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        long total = 0L;
        for (StatBase stat : StatList.MINE_BLOCK_STATS) {
            if (stat != null) {
                total += player.getStatFile().readStat(stat);
            }
        }
        sender.sendMessage(new TextComponentString(String.format(
                "%s total blocks mined: %d", player.getName(), total)));
    }
}
