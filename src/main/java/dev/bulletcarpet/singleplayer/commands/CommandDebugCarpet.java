package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import dev.bulletcarpet.singleplayer.worldedit.WorldEditBridge;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public class CommandDebugCarpet extends CommandBase {
    @Override
    public String getName() {
        return "debugcarpet";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/debugcarpet";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        int fakePlayers = 0;
        for (EntityPlayerMP p : server.getPlayerList().getPlayers()) {
            if (p instanceof EntityPlayerMPFake) {
                fakePlayers++;
            }
        }
        sender.sendMessage(new TextComponentString(String.format(
                "%s | Rules: %d (%d modified) | WorldEdit: %s (enabled=%s) | Fake players: %d | Locked: %s",
                SingleplayerCarpetSettings.VERSION,
                SingleplayerCarpetSettings.getAllRules().size(),
                SingleplayerCarpetSettings.findNonDefault().size(),
                WorldEditBridge.worldEditPresent ? "bundled" : "missing",
                WorldEditBridge.worldEditEnabled(),
                fakePlayers,
                SingleplayerCarpetSettings.isLocked())));
    }
}
