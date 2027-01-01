package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import dev.bulletcarpet.singleplayer.worldedit.WorldEditBridge;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;

public class CommandDebugCarpet extends AbstractCommand {
    @Override
    public String getName() {
        return "debugcarpet";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/debugcarpet";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        int fakePlayers = 0;
        for (ServerPlayerEntity p : server.getPlayerManager().getAll()) {
            if (p instanceof EntityPlayerMPFake) {
                fakePlayers++;
            }
        }
        sender.sendMessage(new LiteralText(String.format(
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
