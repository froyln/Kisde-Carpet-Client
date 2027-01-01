package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.helpers.StatHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class EntityPlayerMPDeathMixin {
    @Inject(method = "incrementStat(Lnet/minecraft/stat/Stat;I)V", at = @At("HEAD"), cancellable = true)
    private void kisde$fakePlayerStats(Stat stat, int amount, CallbackInfo ci) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
        if (!SingleplayerCarpetSettings.fakePlayerStats
                && self instanceof EntityPlayerMPFake
                && SingleplayerCarpetSettings.isActiveForServerWorld(self.world)) {
            ci.cancel();
        }
    }

    @Inject(method = "incrementStat(Lnet/minecraft/stat/Stat;I)V", at = @At("TAIL"))
    private void kisde$updateStatScoreboards(Stat stat, int amount, CallbackInfo ci) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self.world)) {
            StatHelper.onPlayerStatAdded(self, stat, amount);
        }
    }

    @Inject(method = "die(Lnet/minecraft/entity/damage/DamageSource;)V", at = @At("TAIL"))
    private void kisde$playerSkullByChargedCreeper(DamageSource cause, CallbackInfo ci) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                || !SingleplayerCarpetSettings.playerSkullsByChargedCreeper
                || cause == null) {
            return;
        }
        Entity attacker = cause.getAttacker();
        if (attacker instanceof CreeperEntity && ((CreeperEntity) attacker).isCharged()) {
            ItemStack skull = new ItemStack(Items.SKULL, 1, 3);
            NbtCompound tag = new NbtCompound();
            tag.putString("SkullOwner", self.getName());
            skull.setNbt(tag);
            self.dropItem(skull, 0.0F);
        }
    }
}
