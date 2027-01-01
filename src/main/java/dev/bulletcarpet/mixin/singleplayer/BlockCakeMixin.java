package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.CakeBlock;
import net.minecraft.entity.living.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CakeBlock.class)
public abstract class BlockCakeMixin {
    @Redirect(
            method = "eat(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;Lnet/minecraft/entity/living/player/PlayerEntity;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/living/player/PlayerEntity;canEat(Z)Z")
    )
    private boolean kisde$cakeAlwaysEat(PlayerEntity player, boolean ignoreHunger) {
        if (SingleplayerCarpetSettings.isActiveForWorld(player.world) && SingleplayerCarpetSettings.cakeAlwaysEat) {
            return true;
        }
        return player.canEat(ignoreHunger);
    }
}
