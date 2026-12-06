package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.CarefulDropHelper;
import dev.bulletcarpet.singleplayer.rules.CarpetMessenger;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandSubscribe extends CommandBase {
    @Override
    public String getName() {
        return "subscribe";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/subscribe <carefulDrop|carefulBreak>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 1) {
            throw new WrongUsageException(getUsage(sender));
        }
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        if ("carefulDrop".equalsIgnoreCase(args[0])) {
            boolean subscribed = CarefulDropHelper.toggleSubscription(player.getUniqueID());
            sender.sendMessage(CarpetMessenger.text(
                    (subscribed ? "Subscribed to " : "Unsubscribed from ") + "carefulDrop",
                    subscribed ? TextFormatting.GREEN : TextFormatting.YELLOW,
                    false,
                    false
            ));
            return;
        }
        if ("carefulBreak".equalsIgnoreCase(args[0])) {
            boolean subscribed = CarefulDropHelper.toggleBreakSubscription(player.getUniqueID());
            sender.sendMessage(CarpetMessenger.text(
                    (subscribed ? "Subscribed to " : "Unsubscribed from ") + "carefulBreak",
                    subscribed ? TextFormatting.GREEN : TextFormatting.YELLOW,
                    false,
                    false
            ));
            return;
        }
        throw new WrongUsageException(getUsage(sender));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "carefulDrop", "carefulBreak");
        }
        return Collections.emptyList();
    }
}
