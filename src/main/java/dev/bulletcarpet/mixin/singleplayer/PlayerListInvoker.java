package dev.bulletcarpet.mixin.singleplayer;

import net.minecraft.server.PlayerManager;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.scoreboard.ServerScoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PlayerManager.class)
public interface PlayerListInvoker {
    @Invoker("updateScoreboard")
    void kisde$sendScoreboard(ServerScoreboard scoreboardIn, ServerPlayerEntity playerIn);
}
