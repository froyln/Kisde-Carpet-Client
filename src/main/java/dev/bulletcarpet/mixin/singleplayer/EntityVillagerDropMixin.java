package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityVillager.class)
public abstract class EntityVillagerDropMixin {
    @Shadow
    @Final
    private InventoryBasic villagerInventory;

    @Inject(method = "onDeath(Lnet/minecraft/util/DamageSource;)V", at = @At("HEAD"))
    private void kisde$villagerInventoryDropFix(DamageSource cause, CallbackInfo ci) {
        EntityVillager self = (EntityVillager) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                || !SingleplayerCarpetSettings.villagerInventoryDropFix
                || !self.world.getGameRules().getBoolean("doMobLoot")) {
            return;
        }
        for (int i = 0; i < this.villagerInventory.getSizeInventory(); i++) {
            ItemStack stack = this.villagerInventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                self.entityDropItem(stack.copy(), 0.0F);
                this.villagerInventory.setInventorySlotContents(i, ItemStack.EMPTY);
            }
        }
    }
}
