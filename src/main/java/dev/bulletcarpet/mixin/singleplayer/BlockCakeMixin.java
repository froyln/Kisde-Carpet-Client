package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockCake;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockCake.class)
public abstract class BlockCakeMixin {
    @Redirect(
            method = "eatCake(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/player/EntityPlayer;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;canEat(Z)Z")
    )
    private boolean kisde$cakeAlwaysEat(EntityPlayer player, boolean ignoreHunger) {
        if (SingleplayerCarpetSettings.isActiveForWorld(player.world) && SingleplayerCarpetSettings.cakeAlwaysEat) {
            return true;
        }
        return player.canEat(ignoreHunger);
    }
}
