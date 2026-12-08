package dev.bulletcarpet.singleplayer.commands;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

public class CommandEntityInfo extends CommandBase {
    @Override
    public String getName() {
        return "entityinfo";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/entityinfo [entity]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return SingleplayerCarpetSettings.commandEntityInfo;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!SingleplayerCarpetSettings.commandEntityInfo) {
            throw new CommandException("/entityinfo is disabled (/carpet commandEntityInfo true)");
        }
        Entity entity = args.length >= 1 ? getEntity(server, sender, args[0]) : sender.getCommandSenderEntity();
        if (entity == null) {
            throw new CommandException("No target entity found");
        }
        String entityType;
        if (entity instanceof EntityPlayer) {
            entityType = "minecraft:player";
        } else {
            ResourceLocation key = EntityList.getKey(entity);
            entityType = key != null ? key.toString() : entity.getClass().getSimpleName();
        }
        sender.sendMessage(new TextComponentString(String.format(
                "Entity: %s (%s, id=%d, dim=%d)",
                entity.getName(), entityType, entity.getEntityId(), entity.dimension)));
        sender.sendMessage(new TextComponentString(String.format(
                " - Pos: (%.3f, %.3f, %.3f) | Motion: (%.4f, %.4f, %.4f) | Yaw/Pitch: %.1f/%.1f",
                entity.posX, entity.posY, entity.posZ,
                entity.motionX, entity.motionY, entity.motionZ,
                entity.rotationYaw, entity.rotationPitch)));
        if (entity instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) entity;
            sender.sendMessage(new TextComponentString(String.format(
                    " - Health: %.1f / %.1f | OnGround: %s | Age: %d ticks",
                    living.getHealth(), living.getMaxHealth(), entity.onGround, entity.ticksExisted)));
        } else {
            sender.sendMessage(new TextComponentString(String.format(
                    " - OnGround: %s | Age: %d ticks | Tags: %s",
                    entity.onGround, entity.ticksExisted, entity.getTags())));
        }
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args,
                                          @Nullable BlockPos targetPos) {
        if (!SingleplayerCarpetSettings.commandEntityInfo) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        return Collections.emptyList();
    }
}
