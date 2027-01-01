package dev.bulletcarpet.singleplayer.rules;

import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;

public final class CarpetMessenger {
    private CarpetMessenger() {
    }

    public static Text text(String text, Formatting color, boolean bold, boolean underline) {
        LiteralText component = new LiteralText(text);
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

    public static Text clickable(String text, Formatting color, boolean bold, boolean underline,
                                           String hoverText, ClickEvent.Action action, String command) {
        Text component = text(text, color, bold, underline);
        Style style = component.getStyle();
        if (hoverText != null) {
            style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new LiteralText(hoverText)));
        }
        if (action != null && command != null) {
            style.setClickEvent(new ClickEvent(action, command));
        }
        return component;
    }
}
