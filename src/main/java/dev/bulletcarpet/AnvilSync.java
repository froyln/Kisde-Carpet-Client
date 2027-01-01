package dev.bulletcarpet;

import net.minecraft.client.Minecraft;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.network.PacketByteBuf;

public final class AnvilSync {
    public static final String CHANNEL = "bc:anvil";

    public static void receive(PacketByteBuf data) {
        if (data.readableBytes() != 9) return;
        int window = data.readInt(), cost = data.readInt();
        boolean uncapped = data.readBoolean();
        Minecraft mc = Minecraft.getInstance();
        if (window < 1 || window > 255 || cost < 0 || mc.player == null || !LiteModBulletCarpet.serverHasChannel(CHANNEL)) return;
        apply(mc.player.menu, window, cost, uncapped);
    }

    static boolean apply(InventoryMenu container, int window, int cost, boolean uncapped) {
        if (!(container instanceof AnvilMenu) || !(container instanceof AnvilAccess) || container.networkId != window || window < 1 || window > 255 || cost < 0) return false;
        ((AnvilMenu)container).repairCost = cost;
        ((AnvilAccess)container).kisde$setUncappedCost(uncapped);
        return true;
    }
}
