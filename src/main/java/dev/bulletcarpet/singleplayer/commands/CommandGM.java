package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.GameType;

public class CommandGM extends CommandBase {
    private final String name;
    private final GameType type;

    public CommandGM(String name, GameType type) {
        this.name = name;
        this.type = type;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/" + name;
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        boolean permitted = SingleplayerCarpetSettings.commandPermitted("commandGM", sender)
                || ("gmc".equals(name) && SingleplayerCarpetSettings.commandGMC)
                || ("gms".equals(name) && SingleplayerCarpetSettings.commandGMS);
        return permitted
                && !(SingleplayerCarpetSettings.opPlayerNoCheat
                && sender.getCommandSenderEntity() instanceof EntityPlayerMP
                && sender.canUseCommand(2, name));
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!checkPermission(server, sender)) {
            throw new CommandException("commands.generic.permission");
        }
        if (args.length != 0) {
            throw new WrongUsageException(getUsage(sender));
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        player.setGameType(type);
        player.fallDistance = 0.0F;
    }
}
