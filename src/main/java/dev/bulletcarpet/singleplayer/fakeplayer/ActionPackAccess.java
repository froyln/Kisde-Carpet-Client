package dev.bulletcarpet.singleplayer.fakeplayer;

import net.minecraft.entity.player.EntityPlayerMP;

public interface ActionPackAccess {
    EntityPlayerActionPack kisde$getActionPack();

    static EntityPlayerActionPack of(EntityPlayerMP player) {
        return ((ActionPackAccess) player).kisde$getActionPack();
    }
}
