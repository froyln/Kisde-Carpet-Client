package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.fakeplayer.ActionPackAccess;
import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerActionPack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class EntityPlayerMPActionPackMixin implements ActionPackAccess {
    @Unique
    private EntityPlayerActionPack kisde$actionPack;

    @Override
    public EntityPlayerActionPack kisde$getActionPack() {
        if (this.kisde$actionPack == null) {
            this.kisde$actionPack = new EntityPlayerActionPack((ServerPlayerEntity) (Object) this);
        }
        return this.kisde$actionPack;
    }

    @Inject(method = "tick()V", at = @At("HEAD"))
    private void kisde$tickActionPack(CallbackInfo ci) {
        if (this.kisde$actionPack != null) {
            this.kisde$actionPack.onUpdate();
        }
    }
}
