package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.world.GameMode;

public class CommandGM extends AbstractCommand {
    private final String name;
    private final GameMode type;

    public CommandGM(String name, GameMode type) {
        this.name = name;
        this.type = type;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/" + name;
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        boolean permitted = SingleplayerCarpetSettings.commandPermitted("commandGM", sender)
                || ("gmc".equals(name) && SingleplayerCarpetSettings.commandGMC)
                || ("gms".equals(name) && SingleplayerCarpetSettings.commandGMS);
        return permitted
                && !(SingleplayerCarpetSettings.opPlayerNoCheat
                && sender.asEntity() instanceof ServerPlayerEntity
                && sender.canUseCommand(2, name));
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!canUse(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        if (args.length != 0) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        ServerPlayerEntity player = asPlayer(sender);
        player.setGameMode(type);
        player.fallDistance = 0.0F;
    }
}
