package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.CarefulDropHelper;
import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityDropItemMixin {
    @Shadow
    public World world;

    @ModifyConstant(method = "readNbt(Lnet/minecraft/nbt/NbtCompound;)V", constant = @Constant(doubleValue = 10.0D))
    private double kisde$reloadEntitySpeedlossFix(double original) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.reloadEntitySpeedlossFix) {
            return Double.MAX_VALUE;
        }
        return original;
    }

    @Inject(method = "writeNbtIfNotMount(Lnet/minecraft/nbt/NbtCompound;)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$duplicationFixRidingEntitys(NbtCompound compound, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.duplicationFixRidingEntitys
                && SingleplayerMixinState.hasPlayerPassenger(self)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(
            method = "dropItem(Lnet/minecraft/item/ItemStack;F)Lnet/minecraft/entity/ItemEntity;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$collectCarefulDrop(ItemStack stack, float offsetY, CallbackInfoReturnable<ItemEntity> cir) {
        if (stack != null && !stack.isEmpty()) {
            CarefulDropHelper.collect(this.world, stack);
            if (stack.isEmpty()) {
                cir.setReturnValue(null);
            }
        }
    }
}
