package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonPart;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;

public final class CreativeOneHitKillHelper {
    private CreativeOneHitKillHelper() {
    }

    public static boolean eligible(Entity target) {
        return !(target instanceof PlayerEntity)
                || (!((PlayerEntity) target).isCreative() && !((PlayerEntity) target).isSpectator());
    }

    public static boolean attack(PlayerEntity player, Entity target) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(player.world)) {
            return false;
        }
        if ((!SingleplayerCarpetSettings.creativeOneHitKill && !SingleplayerCarpetSettings.creativeOneHitKillArea)
                || !player.isCreative() || !eligible(target)) {
            return false;
        }
        Box area = SingleplayerCarpetSettings.creativeOneHitKillArea && player.isSneaking()
                ? target.getShape().grown(2.0D, 0.5D, 2.0D)
                : null;
        kill(target);
        player.world.playSound(null, player.x, player.y, player.z,
                SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, SoundCategory.PLAYERS, 1.0F, 1.0F);
        if (area != null) {
            for (Entity entity : player.world.getEntities(player, area)) {
                if (entity != target && entity.canBePunched() && eligible(entity)
                        && !(entity instanceof DecorationEntity) && !(entity instanceof ArmorStandEntity)) {
                    kill(entity);
                }
            }
            player.world.playSound(null, player.x, player.y, player.z,
                    SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        return true;
    }

    private static void kill(Entity entity) {
        if (entity instanceof EnderDragonPart && ((EnderDragonPart) entity).dragon instanceof EnderDragonEntity) {
            EnderDragonEntity dragon = (EnderDragonEntity) ((EnderDragonPart) entity).dragon;
            for (EnderDragonPart part : dragon.parts) {
                part.remove();
            }
            dragon.discard();
        } else {
            entity.discard();
        }
    }
}
