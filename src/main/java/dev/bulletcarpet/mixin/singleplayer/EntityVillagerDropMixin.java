package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.TradeOffers;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerEntity.class)
public abstract class EntityVillagerDropMixin {
    @Shadow
    @Final
    private SimpleInventory inventory;

    @Shadow
    private int profession;

    @Shadow
    private int career;

    @Shadow
    private int careerLevel;

    @Shadow
    private TradeOffers traderOffers;

    @Shadow
    public abstract int getProfession();

    @Inject(method = "<init>(Lnet/minecraft/world/World;I)V", at = @At("RETURN"))
    private void kisde$villagersRandomStart(World worldIn, int professionId, CallbackInfo ci) {
        VillagerEntity self = (VillagerEntity) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.villagersRandomStart) {
            this.profession = self.getRandom().nextInt(120);
        }
    }

    @Inject(
            method = "mobAiTick()V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/entity/living/mob/passive/VillagerEntity;profession:I", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)
    )
    private void kisde$villagerTickingRate(CallbackInfo ci) {
        VillagerEntity self = (VillagerEntity) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                && SingleplayerCarpetSettings.villagerTickingRate > 0) {
            this.profession = SingleplayerCarpetSettings.villagerTickingRate;
        }
    }

    @Inject(method = "levelUp()V", at = @At("TAIL"))
    private void kisde$elytraTradable(CallbackInfo ci) {
        VillagerEntity self = (VillagerEntity) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                || !SingleplayerCarpetSettings.elytraTradable
                || this.traderOffers == null) {
            return;
        }
        int i = this.career - 1;
        int j = this.careerLevel - 1;
        if (this.getProfession() == 4 && i == 1 && j == 3) {
            int leatherCount = 15 + self.getRandom().nextInt(50);
            int emeraldCount = 20 + self.getRandom().nextInt(45);
            this.traderOffers.add(new TradeOffer(
                    new ItemStack(Items.LEATHER, leatherCount),
                    new ItemStack(Items.EMERALD, emeraldCount),
                    new ItemStack(Items.ELYTRA)
            ));
        }
    }

    @Inject(method = "die(Lnet/minecraft/entity/damage/DamageSource;)V", at = @At("HEAD"))
    private void kisde$villagerInventoryDropFix(DamageSource cause, CallbackInfo ci) {
        VillagerEntity self = (VillagerEntity) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                || !SingleplayerCarpetSettings.villagerInventoryDropFix
                || !self.world.getGameRules().getBoolean("doMobLoot")) {
            return;
        }
        for (int i = 0; i < this.inventory.getSize(); i++) {
            ItemStack stack = this.inventory.getItem(i);
            if (!stack.isEmpty()) {
                self.dropItem(stack.copy(), 0.0F);
                this.inventory.setItem(i, ItemStack.EMPTY);
            }
        }
    }
}
