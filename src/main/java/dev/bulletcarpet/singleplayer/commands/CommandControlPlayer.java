package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.fakeplayer.PlayerControlHelper;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandControlPlayer extends CommandBase {
    @Override
    public String getName() {
        return "controlplayer";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/controlplayer <name|stop>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return sender instanceof EntityPlayerMP && (PlayerControlHelper.active((EntityPlayerMP) sender)
                || sender.canUseCommand(2, getName()));
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        NetHandlerPlayServer connection = player.connection;
        if (args.length != 1) {
            throw new WrongUsageException(getUsage(sender));
        }
        if ("stop".equalsIgnoreCase(args[0])) {
            if (!PlayerControlHelper.stop(player, true)) {
                throw new CommandException("You are not controlling a fake player");
            }
            connection.player.sendMessage(new TextComponentString("Player control stopped"));
            return;
        }
        PlayerControlHelper.start(player, server.getPlayerList().getPlayerByUsername(args[0]));
        connection.player.sendMessage(new TextComponentString("Player control started"));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (args.length != 1) {
            return Collections.emptyList();
        }
        List<String> names = new ArrayList<>();
        names.add("stop");
        if (sender.canUseCommand(2, getName())) {
            for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
                if (player instanceof EntityPlayerMPFake && !PlayerControlHelper.active(player)) {
                    names.add(player.getName());
                }
            }
        }
        return getListOfStringsMatchingLastWord(args, names);
    }
}
