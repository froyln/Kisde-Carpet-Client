package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandEntityInfo extends AbstractCommand {
    @Override
    public String getName() {
        return "entityinfo";
    }

    @Override
    public String getUsage(CommandSource sender) {
        return "/entityinfo [entity]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canUse(MinecraftServer server, CommandSource sender) {
        return SingleplayerCarpetSettings.commandEntityInfo;
    }

    @Override
    public void run(MinecraftServer server, CommandSource sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandEntityInfo) {
            throw new CommandException("/entityinfo is disabled (/carpet commandEntityInfo true)");
        }
        Entity entity = args.length >= 1 ? parseEntity(server, sender, args[0]) : sender.asEntity();
        if (entity == null) {
            throw new CommandException("No target entity found");
        }
        String entityType;
        if (entity instanceof PlayerEntity) {
            entityType = "minecraft:player";
        } else {
            Identifier key = Entities.getKey(entity);
            entityType = key != null ? key.toString() : entity.getClass().getSimpleName();
        }
        sender.sendMessage(new LiteralText(String.format(
                "Entity: %s (%s, id=%d, dim=%d)",
                entity.getName(), entityType, entity.getNetworkId(), entity.dimension)));
        sender.sendMessage(new LiteralText(String.format(
                " - Pos: (%.3f, %.3f, %.3f) | Motion: (%.4f, %.4f, %.4f) | Yaw/Pitch: %.1f/%.1f",
                entity.x, entity.y, entity.z,
                entity.velocityX, entity.velocityY, entity.velocityZ,
                entity.yaw, entity.pitch)));
        if (entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity) entity;
            sender.sendMessage(new LiteralText(String.format(
                    " - Health: %.1f / %.1f | OnGround: %s | Age: %d ticks",
                    living.getHealth(), living.getMaxHealth(), entity.onGround, entity.ticks)));
        } else {
            sender.sendMessage(new LiteralText(String.format(
                    " - OnGround: %s | Age: %d ticks | Tags: %s",
                    entity.onGround, entity.ticks, entity.getCommandTags())));
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer server, CommandSource sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandEntityInfo) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return suggestMatching(args, server.getPlayerNames());
        }
        return Collections.emptyList();
    }
}
