package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandGrow extends CommandBase {
    @Override
    public String getName() {
        return "grow";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/grow <x> <y> <z> [times]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandGrow && super.checkPermission(server, sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandGrow) {
            throw new CommandException("/grow is disabled (/carpet commandGrow true)");
        }
        if (args.length < 3 || args.length > 4) {
            throw new WrongUsageException(getUsage(sender));
        }
        BlockPos pos = parseBlockPos(sender, args, 0, false);
        int times = args.length == 4 ? parseInt(args[3], 1, 100) : 1;
        World world = sender.getEntityWorld();
        int applied = 0;
        for (int i = 0; i < times; i++) {
            IBlockState state = world.getBlockState(pos);
            if (!(state.getBlock() instanceof IGrowable)) {
                break;
            }
            IGrowable growable = (IGrowable) state.getBlock();
            if (!growable.canGrow(world, pos, state, false)) {
                break;
            }
            growable.grow(world, world.rand, pos, state);
            applied++;
        }
        sender.sendMessage(new TextComponentString("Applied " + applied + " growth step(s) at " + pos.getX() + " " + pos.getY() + " " + pos.getZ()));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandGrow) {
            return Collections.emptyList();
        }
        if (args.length >= 1 && args.length <= 3) {
            return getTabCompletionCoordinate(args, 0, targetPos);
        }
        return Collections.emptyList();
    }
}
