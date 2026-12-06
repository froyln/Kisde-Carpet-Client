package dev.bulletcarpet.singleplayer.commands;

import net.minecraft.block.state.IBlockState;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import java.util.LinkedHashSet;
import java.util.Set;

public class CommandPalette extends CommandBase {
    @Override
    public String getName() {
        return "palette";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/palette [x y z]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        BlockPos pos = args.length >= 3 ? parseBlockPos(sender, args, 0, false) : sender.getPosition();
        World world = sender.getEntityWorld();
        Chunk chunk = world.getChunk(pos);
        int sectionY = Math.max(0, Math.min(15, pos.getY() >> 4));
        ExtendedBlockStorage storage = chunk.getBlockStorageArray()[sectionY];
        if (storage == null) {
            sender.sendMessage(new TextComponentString("Subchunk y=" + sectionY + " is empty (air only)."));
            return;
        }
        Set<IBlockState> states = new LinkedHashSet<>();
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    states.add(storage.get(x, y, z));
                }
            }
        }
        sender.sendMessage(new TextComponentString(String.format(
                "Subchunk (%d, %d, %d) palette: %d unique block states",
                pos.getX() >> 4, sectionY, pos.getZ() >> 4, states.size())));
    }
}
