package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandBlockInfo extends AbstractCommand {
    @Override
    public String getName() {
        return "blockinfo";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/blockinfo <x> <y> <z>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandBlockInfo;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandBlockInfo) {
            throw new CommandException("/blockinfo is disabled (/carpet commandBlockInfo true)");
        }
        if (args.length != 3) {
            throw new IncorrectUsageException(getUsage(sender));
        }
        BlockPos pos = parseBlockPos(sender, args, 0, false);
        World world = sender.getCommandSourceWorld();
        BlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        int meta = block.getMetadataFromState(state);
        int blockLight = world.getLight(LightType.BLOCK, pos);
        int skyLight = world.getLight(LightType.SKY, pos);
        int power = world.getNeighborSignal(pos);
        BlockEntity te = world.getBlockEntity(pos);

        sender.sendMessage(new LiteralText(String.format(
                "Block at (%d, %d, %d): %s (meta=%d)", pos.getX(), pos.getY(), pos.getZ(), state, meta)));
        sender.sendMessage(new LiteralText(String.format(
                " - Light: sky=%d, block=%d | Redstone power=%d | Hardness=%.2f | Opacity=%d",
                skyLight, blockLight, power, state.getMiningSpeed(world, pos), state.getOpacity())));
        String teName = "none";
        if (te != null) {
            Identifier teKey = BlockEntity.getKey(te.getClass());
            teName = teKey != null ? teKey.toString() : te.getClass().getSimpleName();
        }
        sender.sendMessage(new LiteralText(String.format(
                " - Material: solid=%s, opaque=%s, fullCube=%s | TileEntity=%s",
                state.getMaterial().isSolid(), state.isSolidRender(), state.isCube(),
                teName)));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandBlockInfo) {
            return Collections.emptyList();
        }
        if (args.length >= 1 && args.length <= 3) {
            return suggestCoordinate(args, 0, targetPos);
        }
        return Collections.emptyList();
    }
}
