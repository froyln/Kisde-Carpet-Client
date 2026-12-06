package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.fakeplayer.EntityPlayerMPFake;
import dev.bulletcarpet.singleplayer.helpers.StatHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatBase;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerMP.class)
public abstract class EntityPlayerMPDeathMixin {
    @Inject(method = "addStat(Lnet/minecraft/stats/StatBase;I)V", at = @At("HEAD"), cancellable = true)
    private void kisde$fakePlayerStats(StatBase stat, int amount, CallbackInfo ci) {
        EntityPlayerMP self = (EntityPlayerMP) (Object) this;
        if (!SingleplayerCarpetSettings.fakePlayerStats
                && self instanceof EntityPlayerMPFake
                && SingleplayerCarpetSettings.isActiveForServerWorld(self.world)) {
            ci.cancel();
        }
    }

    @Inject(method = "addStat(Lnet/minecraft/stats/StatBase;I)V", at = @At("TAIL"))
    private void kisde$updateStatScoreboards(StatBase stat, int amount, CallbackInfo ci) {
        EntityPlayerMP self = (EntityPlayerMP) (Object) this;
        if (SingleplayerCarpetSettings.isActiveForServerWorld(self.world)) {
            StatHelper.onPlayerStatAdded(self, stat, amount);
        }
    }

    @Inject(method = "onDeath(Lnet/minecraft/util/DamageSource;)V", at = @At("TAIL"))
    private void kisde$playerSkullByChargedCreeper(DamageSource cause, CallbackInfo ci) {
        EntityPlayerMP self = (EntityPlayerMP) (Object) this;
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(self.world)
                || !SingleplayerCarpetSettings.playerSkullsByChargedCreeper
                || cause == null) {
            return;
        }
        Entity attacker = cause.getTrueSource();
        if (attacker instanceof EntityCreeper && ((EntityCreeper) attacker).getPowered()) {
            ItemStack skull = new ItemStack(Items.SKULL, 1, 3);
            NBTTagCompound tag = new NBTTagCompound();
            tag.setString("SkullOwner", self.getName());
            skull.setTagCompound(tag);
            self.entityDropItem(skull, 0.0F);
        }
    }
}
