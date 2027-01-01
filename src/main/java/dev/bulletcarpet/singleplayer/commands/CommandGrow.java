package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.state.BlockState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandGrow extends AbstractCommand {
    @Override
    public String getName() {
        return "grow";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/grow <x> <y> <z> [times]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandGrow && super.canUse(server, sender);
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandGrow) {
            throw new CommandException("/grow is disabled (/carpet commandGrow true)");
        }
        if (args.length < 3 || args.length > 4) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        BlockPos pos = parseBlockPos(sender, args, 0, false);
        int times = args.length == 4 ? parseInt(args[3], 1, 100) : 1;
        World world = sender.getCommandSourceWorld();
        int applied = 0;
        for (int i = 0; i < times; i++) {
            BlockState state = world.getBlockState(pos);
            if (!(state.getBlock() instanceof Fertilizable)) {
                break;
            }
            Fertilizable growable = (Fertilizable) state.getBlock();
            if (!growable.canGrow(world, pos, state, false)) {
                break;
            }
            growable.grow(world, world.random, pos, state);
            applied++;
        }
        sender.sendMessage(new LiteralText("Applied " + applied + " growth step(s) at " + pos.getX() + " " + pos.getY() + " " + pos.getZ()));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandGrow) {
            return Collections.emptyList();
        }
        if (args.length >= 1 && args.length <= 3) {
            return suggestCoordinate(args, 0, targetPos);
        }
        return Collections.emptyList();
    }
}
