package dev.bulletcarpet.singleplayer.rules;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.event.ClickEvent;
import net.minecraft.util.text.event.HoverEvent;

public final class CarpetMessenger {
    private CarpetMessenger() {
    }

    public static ITextComponent text(String text, TextFormatting color, boolean bold, boolean underline) {
        TextComponentString component = new TextComponentString(text);
        Style style = new Style();
        if (color != null) {
            style.setColor(color);
        }
        if (bold) {
            style.setBold(true);
        }
        if (underline) {
            style.setUnderlined(true);
        }
        component.setStyle(style);
        return component;
    }

    public static ITextComponent clickable(String text, TextFormatting color, boolean bold, boolean underline,
                                           String hoverText, ClickEvent.Action action, String command) {
        ITextComponent component = text(text, color, bold, underline);
        Style style = component.getStyle();
        if (hoverText != null) {
            style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponentString(hoverText)));
        }
        if (action != null && command != null) {
            style.setClickEvent(new ClickEvent(action, command));
        }
        return component;
    }
}
