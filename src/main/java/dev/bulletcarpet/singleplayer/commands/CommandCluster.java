package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

public class CommandCluster extends AbstractCommand {
    @Override
    public String getName() {
        return "cluster";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/cluster [chunkX chunkZ]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandCluster && super.canUse(server, sender);
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandCluster) {
            throw new CommandException("/cluster is disabled (/carpet commandCluster true)");
        }
        BlockPos pos = sender.getCommandSourceBlockPos();
        int cx = args.length >= 2 ? parseInt(args[0]) : pos.getX() >> 4;
        int cz = args.length >= 2 ? parseInt(args[1]) : pos.getZ() >> 4;
        long key = ChunkPos.toLong(cx, cz);
        long mixed = HashCommon.mix(key);
        sender.sendMessage(new LiteralText(String.format(
                "Chunk (%d, %d) key=%d, FastUtil mix=0x%016X (bucket%%1024=%d)",
                cx, cz, key, mixed, (int) (mixed & 1023L))));
    }
}
