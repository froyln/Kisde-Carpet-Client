package dev.bulletcarpet.singleplayer.commands;

import net.minecraft.block.state.BlockState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import java.util.LinkedHashSet;
import java.util.Set;

public class CommandPalette extends AbstractCommand {
    @Override
    public String getName() {
        return "palette";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/palette [x y z]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        BlockPos pos = args.length >= 3 ? parseBlockPos(sender, args, 0, false) : sender.getCommandSourceBlockPos();
        World world = sender.getCommandSourceWorld();
        WorldChunk chunk = world.getChunk(pos);
        int sectionY = Math.max(0, Math.min(15, pos.getY() >> 4));
        WorldChunkSection storage = chunk.getSections()[sectionY];
        if (storage == null) {
            sender.sendMessage(new LiteralText("Subchunk y=" + sectionY + " is empty (air only)."));
            return;
        }
        Set<BlockState> states = new LinkedHashSet<>();
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    states.add(storage.getBlockState(x, y, z));
                }
            }
        }
        sender.sendMessage(new LiteralText(String.format(
                "Subchunk (%d, %d, %d) palette: %d unique block states",
                pos.getX() >> 4, sectionY, pos.getZ() >> 4, states.size())));
    }
}
