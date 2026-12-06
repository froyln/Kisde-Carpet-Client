package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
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

    @Shadow
    private int randomTickDivider;

    @Shadow
    private int careerId;

    @Shadow
    private int careerLevel;

    @Shadow
    private MerchantRecipeList buyingList;

    @Shadow
    public abstract int getProfession();

    @Inject(method = "<init>(Lnet/minecraft/world/World;I)V", at = @At("RETURN"))
    private void kisde$villagersRandomStart(World worldIn, int professionId, CallbackInfo ci) {
        EntityVillager self = (EntityVillager) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.villagersRandomStart) {
            this.randomTickDivider = self.getRNG().nextInt(120);
        }
    }

    @Inject(
            method = "updateAITasks()V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/passive/EntityVillager;randomTickDivider:I", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)
    )
    private void kisde$villagerTickingRate(CallbackInfo ci) {
        EntityVillager self = (EntityVillager) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                && SingleplayerCarpetSettings.villagerTickingRate > 0) {
            this.randomTickDivider = SingleplayerCarpetSettings.villagerTickingRate;
        }
    }

    @Inject(method = "populateBuyingList()V", at = @At("TAIL"))
    private void kisde$elytraTradable(CallbackInfo ci) {
        EntityVillager self = (EntityVillager) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                || !SingleplayerCarpetSettings.elytraTradable
                || this.buyingList == null) {
            return;
        }
        int i = this.careerId - 1;
        int j = this.careerLevel - 1;
        if (this.getProfession() == 4 && i == 1 && j == 3) {
            int leatherCount = 15 + self.getRNG().nextInt(50);
            int emeraldCount = 20 + self.getRNG().nextInt(45);
            this.buyingList.add(new MerchantRecipe(
                    new ItemStack(Items.LEATHER, leatherCount),
                    new ItemStack(Items.EMERALD, emeraldCount),
                    new ItemStack(Items.ELYTRA)
            ));
        }
    }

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
