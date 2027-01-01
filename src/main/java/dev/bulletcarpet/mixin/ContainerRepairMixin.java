package dev.bulletcarpet.mixin;

import dev.bulletcarpet.AnvilAccess;
import dev.bulletcarpet.AnvilSync;
import dev.bulletcarpet.LiteModBulletCarpet;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.living.player.PlayerAbilities;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class ContainerRepairMixin implements AnvilAccess {
    @Shadow @Final private World world;
    @Unique private boolean kisde$uncappedCost;
    public void kisde$setUncappedCost(boolean value) { this.kisde$uncappedCost = value; }
    public boolean kisde$hasUncappedCost() { return this.kisde$uncappedCost; }

    @Inject(method = "updateResult", at = @At("HEAD"), cancellable = true)
    private void kisde$serverResult(CallbackInfo ci) {
        if (LiteModBulletCarpet.serverHasChannel(AnvilSync.CHANNEL)) ci.cancel();
    }

    @Redirect(
            method = "updateResult",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/Enchantment;getMaxLevel()I")
    )
    private int kisde$disableAnvilEnchantCap(Enchantment enchantment) {
        if (SingleplayerCarpetSettings.isActiveForWorld(this.world) && SingleplayerCarpetSettings.disableEnchantmentCap) {
            return Short.MAX_VALUE;
        }
        return enchantment.getMaxLevel();
    }

    @Redirect(
            method = "updateResult",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/living/player/PlayerAbilities;creativeMode:Z", ordinal = 1)
    )
    private boolean kisde$disableAnvilXpLimit(PlayerAbilities capabilities) {
        return capabilities.creativeMode
                || (SingleplayerCarpetSettings.isActiveForWorld(this.world) && SingleplayerCarpetSettings.disableAnvilXpLimit);
    }
}
