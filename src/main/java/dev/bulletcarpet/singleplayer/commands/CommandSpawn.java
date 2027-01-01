package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.helpers.MobcapHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandSpawn extends AbstractCommand {
    @Override
    public String getName() {
        return "spawn";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/spawn [mobcaps|entities]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandSpawn;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandSpawn) {
            throw new CommandException("/spawn is disabled (/carpet commandSpawn true)");
        }
        ServerWorld world = (ServerWorld) sender.getCommandSourceWorld();
        int chunks = MobcapHelper.countEligibleSpawningChunks(world);
        if (args.length == 0 || "mobcaps".equalsIgnoreCase(args[0])) {
            sender.sendMessage(new LiteralText(String.format(
                    "Mobcaps in dim %d (%d eligible spawning chunks):", world.dimension.getType().getId(), chunks)));
            for (MobCategory type : MobCategory.values()) {
                int count = world.getEntityCount(type.getType());
                int cap = MobcapHelper.getMobcap(type, chunks);
                sender.sendMessage(new LiteralText(String.format(
                        " - %s: %d / %d", type.name().toLowerCase(), count, cap)));
            }
            return;
        }
        if ("entities".equalsIgnoreCase(args[0])) {
            sender.sendMessage(new LiteralText(String.format(
                    "Loaded entities in dim %d: %d total, %d tile entities, %d players",
                    world.dimension.getType().getId(),
                    world.entities.size(),
                    world.blockEntities.size(),
                    world.players.size())));
            return;
        }
        sender.sendMessage(new LiteralText("Usage: " + getUsage(sender)));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandSpawn) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return suggestMatching(args, "mobcaps", "entities");
        }
        return Collections.emptyList();
    }
}
