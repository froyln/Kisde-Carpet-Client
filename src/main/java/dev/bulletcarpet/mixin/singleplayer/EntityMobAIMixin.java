package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.SingleplayerMixinState;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.living.mob.MobEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class EntityMobAIMixin {
    /** A tag with the mob's own name, which is saved with the mob, so that the name comes back once the rule is off. */
    @Unique
    private static final String KISDE$NAME_TAG = "kisde.displayMobAI:";

    @Shadow
    @Final
    protected GoalSelector goalSelector;

    @Inject(method = "serverTickAi()V", at = @At("TAIL"))
    private void kisde$displayMobAI(CallbackInfo ci) {
        MobEntity self = (MobEntity) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                || !SingleplayerCarpetSettings.displayMobAI) {
            kisde$restoreName(self);
            return;
        }
        String active = SingleplayerMixinState.describeExecutingTasks(this.goalSelector);
        if (!active.isEmpty()) {
            if (kisde$nameTag(self) == null) {
                self.addCommandTag(KISDE$NAME_TAG + (self.isCustomNameVisible() ? "1" : "0") + self.getCustomName());
            }
            self.setCustomName(active);
            self.setCustomNameVisible(true);
        }
    }

    @Unique
    private static void kisde$restoreName(MobEntity self) {
        String tag = kisde$nameTag(self);
        if (tag == null) return;
        self.removeScoreboardTag(tag);
        self.setCustomNameVisible(tag.charAt(KISDE$NAME_TAG.length()) == '1');
        self.setCustomName(tag.substring(KISDE$NAME_TAG.length() + 1));
    }

    @Unique
    private static String kisde$nameTag(MobEntity self) {
        for (String tag : self.getCommandTags()) {
            if (tag.startsWith(KISDE$NAME_TAG)) return tag;
        }
        return null;
    }
}
