package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockFenceGate.class)
public abstract class BlockFenceGateMixin {
    @Redirect(
            method = "canPlaceBlockAt(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/block/material/Material;isSolid()Z")
    )
    private boolean kisde$relaxedFenceGatePlacement(Material material, World worldIn, BlockPos pos) {
        if (SingleplayerCarpetSettings.isActiveForWorld(worldIn)
                && SingleplayerCarpetSettings.relaxedBlockPlacement) {
            return true;
        }
        return material.isSolid();
    }
}
