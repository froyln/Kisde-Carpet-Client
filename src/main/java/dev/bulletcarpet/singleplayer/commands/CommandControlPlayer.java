package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.fakeplayer.PlayerControlHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CommandControlPlayer extends AbstractCommand {
    @Override
    public String getName() {
        return "controlplayer";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/controlplayer <name|stop>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return sender instanceof ServerPlayerEntity && (PlayerControlHelper.active((ServerPlayerEntity) sender)
                || sender.canUseCommand(2, getName()));
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        ServerPlayerEntity player = asPlayer(sender);
        ServerPlayNetworkHandler connection = player.networkHandler;
        if (args.length != 1) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        if ("stop".equalsIgnoreCase(args[0])) {
            if (!PlayerControlHelper.stop(player, true)) {
                throw new CommandException("You are not controlling a fake player");
            }
            connection.player.sendMessage(new LiteralText("Player control stopped"));
            return;
        }
        PlayerControlHelper.start(player, server.getPlayerManager().get(args[0]));
        connection.player.sendMessage(new LiteralText("Player control started"));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (args.length != 1) {
            return Collections.emptyList();
        }
        List<String> names = new ArrayList<>();
        names.add("stop");
        if (sender.canUseCommand(2, getName())) {
            for (ServerPlayerEntity player : server.getPlayerManager().getAll()) {
                if (player instanceof EntityPlayerMPFake && !PlayerControlHelper.active(player)) {
                    names.add(player.getName());
                }
            }
        }
        return suggestMatching(args, names);
    }
}
