package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.CarefulDropHelper;
import dev.bulletcarpet.singleplayer.rules.CarpetMessenger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.BlockPos;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandSubscribe extends AbstractCommand {
    @Override
    public String getName() {
        return "subscribe";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/subscribe <carefulDrop|carefulBreak>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return true;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (args.length != 1) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        ServerPlayerEntity player = asPlayer(sender);
        if ("carefulDrop".equalsIgnoreCase(args[0])) {
            boolean subscribed = CarefulDropHelper.toggleSubscription(player.getUuid());
            sender.sendMessage(CarpetMessenger.text(
                    (subscribed ? "Subscribed to " : "Unsubscribed from ") + "carefulDrop",
                    subscribed ? Formatting.GREEN : Formatting.YELLOW,
                    false,
                    false
            ));
            return;
        }
        if ("carefulBreak".equalsIgnoreCase(args[0])) {
            boolean subscribed = CarefulDropHelper.toggleBreakSubscription(player.getUuid());
            sender.sendMessage(CarpetMessenger.text(
                    (subscribed ? "Subscribed to " : "Unsubscribed from ") + "carefulBreak",
                    subscribed ? Formatting.GREEN : Formatting.YELLOW,
                    false,
                    false
            ));
            return;
        }
        throw new IncorrectUsageException(getUsage(sender));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (args.length == 1) {
            return suggestMatching(args, "carefulDrop", "carefulBreak");
        }
        return Collections.emptyList();
    }
}
