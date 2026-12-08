package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.template.PlacementSettings;
import net.minecraft.world.gen.structure.template.Template;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Template.class)
public abstract class TemplateMixin {
    @Shadow
    private BlockPos size;

    @Inject(
            method = "addEntitiesToWorld(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/Mirror;Lnet/minecraft/util/Rotation;Lnet/minecraft/world/gen/structure/StructureBoundingBox;)V",
            at = @At("HEAD")
    )
    private void kisde$structuresReplaceEntities(World worldIn, BlockPos pos, Mirror mirrorIn, Rotation rotationIn, StructureBoundingBox aabb, CallbackInfo ci) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || !SingleplayerCarpetSettings.structuresReplaceEntities) {
            return;
        }
        AxisAlignedBB box;
        if (aabb != null) {
            box = new AxisAlignedBB(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX + 1, aabb.maxY + 1, aabb.maxZ + 1);
        } else if (this.size != null && this.size.getX() > 0 && this.size.getY() > 0 && this.size.getZ() > 0) {
            PlacementSettings settings = new PlacementSettings().setMirror(mirrorIn).setRotation(rotationIn);
            BlockPos corner = pos.add(Template.transformedBlockPos(settings,
                    new BlockPos(this.size.getX() - 1, this.size.getY() - 1, this.size.getZ() - 1)));
            box = new AxisAlignedBB(
                    Math.min(pos.getX(), corner.getX()),
                    Math.min(pos.getY(), corner.getY()),
                    Math.min(pos.getZ(), corner.getZ()),
                    Math.max(pos.getX(), corner.getX()) + 1,
                    Math.max(pos.getY(), corner.getY()) + 1,
                    Math.max(pos.getZ(), corner.getZ()) + 1
            );
        } else {
            return;
        }
        List<Entity> existing = worldIn.getEntitiesWithinAABB(Entity.class, box);
        for (Entity entity : existing) {
            if (!(entity instanceof EntityPlayer)) {
                entity.setDead();
            }
        }
    }
}
