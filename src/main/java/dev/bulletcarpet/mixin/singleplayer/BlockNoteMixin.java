package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.BlockNote;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockNote.class)
public abstract class BlockNoteMixin {
    @Unique
    private int kisde$lastInstrument = -1;

    @Unique
    private static int kisde$getInstrumentId(World worldIn, BlockPos pos) {
        IBlockState below = worldIn.getBlockState(pos.down());
        Material material = below.getMaterial();
        int id = 0;
        if (material == Material.ROCK) id = 1;
        if (material == Material.SAND) id = 2;
        if (material == Material.GLASS) id = 3;
        if (material == Material.WOOD) id = 4;
        Block block = below.getBlock();
        if (block == Blocks.CLAY) id = 5;
        if (block == Blocks.GOLD_BLOCK) id = 6;
        if (block == Blocks.WOOL) id = 7;
        if (block == Blocks.PACKED_ICE) id = 8;
        if (block == Blocks.BONE_BLOCK) id = 9;
        return id;
    }

    @Inject(
            method = "neighborChanged(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/tileentity/TileEntityNote;previousRedstoneState:Z", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)
    )
    private void kisde$noteBlockImitationPowerChange(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.noteBlockImitationOf1_13) {
            this.kisde$lastInstrument = kisde$getInstrumentId(worldIn, pos);
            worldIn.notifyNeighborsOfStateChange(pos, (Block) (Object) this, true);
        }
    }

    @Inject(
            method = "neighborChanged(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At("TAIL")
    )
    private void kisde$noteBlockImitationInstrumentChange(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.noteBlockImitationOf1_13
                && fromPos != null
                && fromPos.equals(pos.down())) {
            int instrument = kisde$getInstrumentId(worldIn, pos);
            if (this.kisde$lastInstrument != instrument) {
                this.kisde$lastInstrument = instrument;
                worldIn.updateObservingBlocksAt(pos, blockIn);
            }
        }
    }

    @Inject(
            method = "onBlockActivated(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/EnumFacing;FFF)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;addStat(Lnet/minecraft/stats/StatBase;)V", shift = At.Shift.AFTER)
    )
    private void kisde$noteBlockImitationTune(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn,
                                              EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.noteBlockImitationOf1_13) {
            worldIn.notifyNeighborsOfStateChange(pos, (Block) (Object) this, true);
        }
    }
}
