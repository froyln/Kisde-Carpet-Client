package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import dev.bulletcarpet.singleplayer.worldedit.WorldEditBridge;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.SPacketBlockChange;
import net.minecraft.server.management.PlayerInteractionManager;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInteractionManager.class)
public abstract class PlayerInteractionWorldEditMixin {
    @Shadow
    public World world;

    @Shadow
    public EntityPlayerMP player;

    @Inject(method = "onBlockClicked(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$worldEditLeftClick(BlockPos pos, EnumFacing side, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && WorldEditBridge.worldEditEnabled()
                && !WorldEditBridge.onLeftClickBlock(this.world, pos, this.player)) {
            this.player.connection.sendPacket(new SPacketBlockChange(this.world, pos));
            ci.cancel();
        }
    }

    @Inject(
            method = "processRightClickBlock(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;FFF)Lnet/minecraft/util/EnumActionResult;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$worldEditRightClickBlock(EntityPlayer player, World worldIn, ItemStack stack, EnumHand hand,
                                                BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ,
                                                CallbackInfoReturnable<EnumActionResult> cir) {
        if (hand == EnumHand.MAIN_HAND
                && player instanceof EntityPlayerMP
                && SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && WorldEditBridge.worldEditEnabled()
                && !WorldEditBridge.onRightClickBlock(worldIn, pos, (EntityPlayerMP) player)) {
            cir.setReturnValue(EnumActionResult.SUCCESS);
        }
    }

    @Inject(
            method = "processRightClick(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/EnumHand;)Lnet/minecraft/util/EnumActionResult;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$worldEditRightClickAir(EntityPlayer player, World worldIn, ItemStack stack, EnumHand hand,
                                              CallbackInfoReturnable<EnumActionResult> cir) {
        if (hand == EnumHand.MAIN_HAND
                && player instanceof EntityPlayerMP
                && SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && WorldEditBridge.worldEditEnabled()
                && !WorldEditBridge.onRightClickAir(worldIn, (EntityPlayerMP) player)) {
            cir.setReturnValue(EnumActionResult.SUCCESS);
        }
    }
}
