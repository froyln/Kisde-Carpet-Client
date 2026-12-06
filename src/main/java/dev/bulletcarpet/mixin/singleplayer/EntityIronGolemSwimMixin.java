package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityIronGolem.class)
public abstract class EntityIronGolemSwimMixin extends EntityLiving {
    protected EntityIronGolemSwimMixin(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "initEntityAI()V", at = @At("TAIL"))
    private void kisde$golemSwimFix(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.golemSwimFix) {
            this.tasks.addTask(0, new EntityAISwimming(this));
        }
    }
}
