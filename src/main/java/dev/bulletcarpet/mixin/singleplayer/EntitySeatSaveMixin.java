package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.PlayerSitHelper;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntitySeatSaveMixin {
    @Inject(method = "writeToNBTOptional(Lnet/minecraft/nbt/NBTTagCompound;)Z", at = @At("HEAD"), cancellable = true)
    private void kisde$skipSavingTransientSeat(NBTTagCompound compound, CallbackInfoReturnable<Boolean> cir) {
        if (PlayerSitHelper.isSeat((Entity) (Object) this)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
