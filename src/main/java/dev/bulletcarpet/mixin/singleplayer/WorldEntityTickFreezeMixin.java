package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.helpers.TickSpeedHelper;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ITickable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(World.class)
public abstract class WorldEntityTickFreezeMixin {
    @Redirect(
            method = "updateEntities()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;updateEntity(Lnet/minecraft/entity/Entity;)V")
    )
    private void kisde$freezeEntityUpdate(World world, Entity entity) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(world)
                && !TickSpeedHelper.processEntities
                && !(entity instanceof EntityPlayer)) {
            return;
        }
        world.updateEntity(entity);
    }

    @Redirect(
            method = "updateEntities()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ITickable;update()V")
    )
    private void kisde$freezeTileEntityUpdate(ITickable tickable) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld((World) (Object) this)
                && !TickSpeedHelper.processEntities) {
            return;
        }
        tickable.update();
    }
}
