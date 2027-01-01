package dev.bulletcarpet.mixin;

import dev.bulletcarpet.AnvilAccess;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.client.gui.screen.inventory.menu.AnvilScreen;
import net.minecraft.entity.living.player.PlayerAbilities;
import net.minecraft.inventory.menu.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AnvilScreen.class)
public abstract class GuiRepairMixin {
    @Shadow @Final private AnvilMenu menu;

    @Redirect(method = "renderLabels", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/living/player/PlayerAbilities;creativeMode:Z"))
    private boolean kisde$costLabel(PlayerAbilities capabilities) {
        return capabilities.creativeMode
                || ((AnvilAccess)this.menu).kisde$hasUncappedCost()
                || (SingleplayerCarpetSettings.isActiveForClient() && SingleplayerCarpetSettings.disableAnvilXpLimit);
    }
}
