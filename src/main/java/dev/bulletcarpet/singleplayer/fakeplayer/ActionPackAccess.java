package dev.bulletcarpet.singleplayer.fakeplayer;

import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public interface ActionPackAccess {
    EntityPlayerActionPack kisde$getActionPack();

    static EntityPlayerActionPack of(ServerPlayerEntity player) {
        return ((ActionPackAccess) player).kisde$getActionPack();
    }
}
