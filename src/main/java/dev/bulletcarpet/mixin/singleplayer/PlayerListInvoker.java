package dev.bulletcarpet.mixin.singleplayer;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.server.management.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(PlayerList.class)
public interface PlayerListInvoker {
    @Invoker("sendScoreboard")
    void kisde$sendScoreboard(ServerScoreboard scoreboardIn, EntityPlayerMP playerIn);
}
