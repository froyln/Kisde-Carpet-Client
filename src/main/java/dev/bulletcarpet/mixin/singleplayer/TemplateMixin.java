package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.BlockMirror;
import net.minecraft.block.BlockRotation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(StructureTemplate.class)
public abstract class TemplateMixin {
    @Shadow
    private BlockPos size;

    @Inject(
            method = "placeEntities(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockMirror;Lnet/minecraft/block/BlockRotation;Lnet/minecraft/world/gen/structure/StructureBox;)V",
            at = @At("HEAD")
    )
    private void kisde$structuresReplaceEntities(World worldIn, BlockPos pos, BlockMirror mirrorIn, BlockRotation rotationIn, StructureBox aabb, CallbackInfo ci) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                || !SingleplayerCarpetSettings.structuresReplaceEntities) {
            return;
        }
        Box box;
        if (aabb != null) {
            box = new Box(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX + 1, aabb.maxY + 1, aabb.maxZ + 1);
        } else if (this.size != null && this.size.getX() > 0 && this.size.getY() > 0 && this.size.getZ() > 0) {
            StructurePlaceSettings settings = new StructurePlaceSettings().setMirror(mirrorIn).setRotation(rotationIn);
            BlockPos corner = pos.add(StructureTemplate.calculateRelativePos(settings,
                    new BlockPos(this.size.getX() - 1, this.size.getY() - 1, this.size.getZ() - 1)));
            box = new Box(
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
        List<Entity> existing = worldIn.getEntitiesOfType(Entity.class, box);
        for (Entity entity : existing) {
            if (!(entity instanceof PlayerEntity)) {
                entity.remove();
            }
        }
    }
}
