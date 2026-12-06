package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

public class CommandRepopulate extends CommandBase {
    @Override
    public String getName() {
        return "repopulate";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/repopulate [chunkX chunkZ]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandRepopulate && super.checkPermission(server, sender);
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandRepopulate) {
            throw new CommandException("/repopulate is disabled (/carpet commandRepopulate true)");
        }
        BlockPos pos = sender.getPosition();
        int cx = args.length >= 2 ? parseInt(args[0]) : pos.getX() >> 4;
        int cz = args.length >= 2 ? parseInt(args[1]) : pos.getZ() >> 4;
        WorldServer world = (WorldServer) sender.getEntityWorld();
        Chunk chunk = world.getChunk(cx, cz);
        chunk.setTerrainPopulated(false);
        chunk.populate(world.getChunkProvider(),
                ((dev.bulletcarpet.mixin.singleplayer.ChunkProviderServerAccessor) world.getChunkProvider()).kisde$getChunkGenerator());
        chunk.markDirty();
        sender.sendMessage(new TextComponentString(String.format("Repopulated chunk (%d, %d).", cx, cz)));
    }
}
