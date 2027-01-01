package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import dev.bulletcarpet.singleplayer.worldedit.WorldEditBridge;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.server.ServerPlayerInteractionManager;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerInteractionManager.class)
public abstract class PlayerInteractionWorldEditMixin {
    @Shadow
    public World world;

    @Shadow
    public ServerPlayerEntity player;

    @Inject(method = "startMiningBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)V", at = @At("HEAD"), cancellable = true)
    private void kisde$worldEditLeftClick(BlockPos pos, Direction side, CallbackInfo ci) {
        if (this.player != null
                && SingleplayerCarpetSettings.isActiveForServerWorld(this.world)
                && WorldEditBridge.worldEditEnabled()
                && !WorldEditBridge.onLeftClickBlock(this.world, pos, this.player)) {
            this.player.networkHandler.sendPacket(new BlockUpdateS2CPacket(this.world, pos));
            ci.cancel();
        }
    }

    @Inject(
            method = "useBlock(Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;FFF)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$worldEditRightClickBlock(PlayerEntity player, World worldIn, ItemStack stack, InteractionHand hand,
                                                BlockPos pos, Direction facing, float hitX, float hitY, float hitZ,
                                                CallbackInfoReturnable<InteractionResult> cir) {
        if (hand == InteractionHand.MAIN_HAND
                && player instanceof ServerPlayerEntity
                && SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && WorldEditBridge.worldEditEnabled()
                && !WorldEditBridge.onRightClickBlock(worldIn, pos, (ServerPlayerEntity) player)) {
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Inject(
            method = "useItem(Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void kisde$worldEditRightClickAir(PlayerEntity player, World worldIn, ItemStack stack, InteractionHand hand,
                                              CallbackInfoReturnable<InteractionResult> cir) {
        if (hand == InteractionHand.MAIN_HAND
                && player instanceof ServerPlayerEntity
                && SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && WorldEditBridge.worldEditEnabled()
                && !WorldEditBridge.onRightClickAir(worldIn, (ServerPlayerEntity) player)) {
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}
