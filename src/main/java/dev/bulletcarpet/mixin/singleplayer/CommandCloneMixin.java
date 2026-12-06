package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.command.CommandClone;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CommandClone.class)
public abstract class CommandCloneMixin {
    @ModifyConstant(method = "execute", constant = @Constant(intValue = 32768))
    private int kisde$customCloneLimit(int original, MinecraftServer server, ICommandSender sender, String[] args) {
        if (SingleplayerCarpetServer.isActiveFor(server)) {
            return SingleplayerCarpetSettings.fillLimit;
        }
        return original;
    }

    @Redirect(
            method = "execute",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;notifyNeighborsRespectDebug(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Z)V")
    )
    private void kisde$cloneUpdates(World world, BlockPos pos, Block blockType, boolean updateObservers) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || SingleplayerCarpetSettings.fillUpdates) {
            world.notifyNeighborsRespectDebug(pos, blockType, updateObservers);
        }
    }
}
