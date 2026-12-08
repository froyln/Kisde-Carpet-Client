package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandBlockInfo extends CommandBase {
    @Override
    public String getName() {
        return "blockinfo";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/blockinfo <x> <y> <z>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandBlockInfo;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandBlockInfo) {
            throw new CommandException("/blockinfo is disabled (/carpet commandBlockInfo true)");
        }
        if (args.length != 3) {
            throw new WrongUsageException(getUsage(sender));
        }
        BlockPos pos = parseBlockPos(sender, args, 0, false);
        World world = sender.getEntityWorld();
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        int meta = block.getMetaFromState(state);
        int blockLight = world.getLightFor(EnumSkyBlock.BLOCK, pos);
        int skyLight = world.getLightFor(EnumSkyBlock.SKY, pos);
        int power = world.getRedstonePowerFromNeighbors(pos);
        TileEntity te = world.getTileEntity(pos);

        sender.sendMessage(new TextComponentString(String.format(
                "Block at (%d, %d, %d): %s (meta=%d)", pos.getX(), pos.getY(), pos.getZ(), state, meta)));
        sender.sendMessage(new TextComponentString(String.format(
                " - Light: sky=%d, block=%d | Redstone power=%d | Hardness=%.2f | Opacity=%d",
                skyLight, blockLight, power, state.getBlockHardness(world, pos), state.getLightOpacity())));
        String teName = "none";
        if (te != null) {
            ResourceLocation teKey = TileEntity.getKey(te.getClass());
            teName = teKey != null ? teKey.toString() : te.getClass().getSimpleName();
        }
        sender.sendMessage(new TextComponentString(String.format(
                " - Material: solid=%s, opaque=%s, fullCube=%s | TileEntity=%s",
                state.getMaterial().isSolid(), state.isOpaqueCube(), state.isFullCube(),
                teName)));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandBlockInfo) {
            return Collections.emptyList();
        }
        if (args.length >= 1 && args.length <= 3) {
            return getTabCompletionCoordinate(args, 0, targetPos);
        }
        return Collections.emptyList();
    }
}
