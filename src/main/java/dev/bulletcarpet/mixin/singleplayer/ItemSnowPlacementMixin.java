package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemSnow;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemSnow.class)
public abstract class ItemSnowPlacementMixin {
    @Redirect(
            method = "onItemUse(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/EnumFacing;FFF)Lnet/minecraft/util/EnumActionResult;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;checkNoEntityCollision(Lnet/minecraft/util/math/AxisAlignedBB;)Z")
    )
    private boolean kisde$ignoreEntityOnSnowUse(World world, AxisAlignedBB aabb,
                                                EntityPlayer player, World worldIn, BlockPos pos, EnumHand hand,
                                                EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (SingleplayerCarpetSettings.isActiveForWorld(world)
                && (SingleplayerCarpetSettings.ignoreEntityWhenPlacing
                || (SingleplayerCarpetSettings.blockPlacementIgnoreEntity && player.isCreative()))) {
            return true;
        }
        return world.checkNoEntityCollision(aabb);
    }
}
