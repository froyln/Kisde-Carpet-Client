package dev.bulletcarpet.mixin.singleplayer;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CloneCommand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CloneCommand.class)
public abstract class CommandCloneMixin {
    // Works together with Tweakeroo, which changes the same limit; the default rule value leaves it to the other mod
    @ModifyExpressionValue(method = "run", at = @At(value = "CONSTANT", args = "intValue=32768"))
    private int kisde$customCloneLimit(int original, @Local(argsOnly = true) MinecraftServer server) {
        if (SingleplayerCarpetServer.isActiveFor(server) && SingleplayerCarpetSettings.fillLimit != 32768) {
            return SingleplayerCarpetSettings.fillLimit;
        }
        return original;
    }

    @Redirect(
            method = "run",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;onBlockChanged(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Z)V")
    )
    private void kisde$cloneUpdates(World world, BlockPos pos, Block blockType, boolean updateObservers) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || SingleplayerCarpetSettings.fillUpdates) {
            world.onBlockChanged(pos, blockType, updateObservers);
        }
    }
}
