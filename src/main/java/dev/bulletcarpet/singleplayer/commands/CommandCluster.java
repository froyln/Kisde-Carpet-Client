package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.text.TextComponentString;

public class CommandCluster extends CommandBase {
    @Override
    public String getName() {
        return "cluster";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/cluster [chunkX chunkZ]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandCluster && super.checkPermission(server, sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandCluster) {
            throw new CommandException("/cluster is disabled (/carpet commandCluster true)");
        }
        BlockPos pos = sender.getPosition();
        int cx = args.length >= 2 ? parseInt(args[0]) : pos.getX() >> 4;
        int cz = args.length >= 2 ? parseInt(args[1]) : pos.getZ() >> 4;
        long key = ChunkPos.asLong(cx, cz);
        long mixed = HashCommon.mix(key);
        sender.sendMessage(new TextComponentString(String.format(
                "Chunk (%d, %d) key=%d, FastUtil mix=0x%016X (bucket%%1024=%d)",
                cx, cz, key, mixed, (int) (mixed & 1023L))));
    }
}
