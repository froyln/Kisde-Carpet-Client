package dev.bulletcarpet.mixin.singleplayer;

import net.minecraft.network.packet.s2c.play.TabListS2CPacket;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TabListS2CPacket.class)
public interface SPacketPlayerListHeaderFooterAccessor {
    @Accessor("header")
    void kisde$setHeader(Text header);

    @Accessor("footer")
    void kisde$setFooter(Text footer);
}
