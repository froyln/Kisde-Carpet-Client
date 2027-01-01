package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.NoteBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NoteBlock.class)
public abstract class BlockNoteMixin {
    @Unique
    private int kisde$lastInstrument = -1;

    @Unique
    private static int kisde$getInstrumentId(World worldIn, BlockPos pos) {
        BlockState below = worldIn.getBlockState(pos.down());
        Material material = below.getMaterial();
        int id = 0;
        if (material == Material.STONE) id = 1;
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
            method = "neighborChanged(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At(value = "FIELD", target = "Lnet/minecraft/block/entity/NoteBlockBlockEntity;powered:Z", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER)
    )
    private void kisde$noteBlockImitationPowerChange(BlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.noteBlockImitationOf1_13) {
            this.kisde$lastInstrument = kisde$getInstrumentId(worldIn, pos);
            worldIn.updateNeighbors(pos, (Block) (Object) this, true);
        }
    }

    @Inject(
            method = "neighborChanged(Lnet/minecraft/block/state/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V",
            at = @At("TAIL")
    )
    private void kisde$noteBlockImitationInstrumentChange(BlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos, CallbackInfo ci) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.noteBlockImitationOf1_13
                && fromPos != null
                && fromPos.equals(pos.down())) {
            int instrument = kisde$getInstrumentId(worldIn, pos);
            if (this.kisde$lastInstrument != instrument) {
                this.kisde$lastInstrument = instrument;
                worldIn.updateObservers(pos, blockIn);
            }
        }
    }

    @Inject(
            method = "use(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/BlockState;Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/util/math/Direction;FFF)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/living/player/PlayerEntity;incrementStat(Lnet/minecraft/stat/Stat;)V", shift = At.Shift.AFTER)
    )
    private void kisde$noteBlockImitationTune(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn,
                                              InteractionHand hand, Direction facing, float hitX, float hitY, float hitZ,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (SingleplayerCarpetSettings.isActiveForServerWorld(worldIn)
                && SingleplayerCarpetSettings.noteBlockImitationOf1_13) {
            worldIn.updateNeighbors(pos, (Block) (Object) this, true);
        }
    }
}
