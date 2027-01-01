package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(IronGolemEntity.class)
public abstract class EntityIronGolemSwimMixin extends MobEntity {
    protected EntityIronGolemSwimMixin(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "initGoals()V", at = @At("TAIL"))
    private void kisde$golemSwimFix(CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && SingleplayerCarpetSettings.golemSwimFix) {
            this.goalSelector.addGoal(0, new SwimGoal(this));
        }
    }
}
