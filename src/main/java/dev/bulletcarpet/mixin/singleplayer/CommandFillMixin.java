package dev.bulletcarpet.mixin.singleplayer;

import dev.bulletcarpet.singleplayer.SingleplayerCarpetServer;
import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;
import net.minecraft.block.Block;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.FillCommand;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FillCommand.class)
public abstract class CommandFillMixin {
    @ModifyConstant(method = "run", constant = @Constant(intValue = 32768))
    private int kisde$customFillLimit(int original, MinecraftServer server, CommandSource sender, String[] args) {
        if (SingleplayerCarpetServer.isActiveFor(server)) {
            return SingleplayerCarpetSettings.fillLimit;
        }
        return original;
    }

    @Redirect(
            method = "run",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;onBlockChanged(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Z)V")
    )
    private void kisde$fillUpdates(World world, BlockPos pos, Block blockType, boolean updateObservers) {
        if (!SingleplayerCarpetSettings.isActiveForServerWorld(world) || SingleplayerCarpetSettings.fillUpdates) {
            world.onBlockChanged(pos, blockType, updateObservers);
        }
    }
}
