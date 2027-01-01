package dev.bulletcarpet;

import java.util.ArrayList;
import java.util.List;
import litematica.data.DataManager;
import malilib.MaLiLibConfigs;
import malilib.gui.util.ScreenContext;
import malilib.gui.widget.button.GenericButton;
import malilib.render.RenderUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.nbt.NbtCompound;
import org.lwjgl.input.Mouse;

public final class SharedSchematicsScreen extends Screen {
    private final Screen parent;
    private final SharedSchematics sharing = SharedSchematics.INSTANCE;
    private final List<GenericButton> widgets = new ArrayList<>();
    private String snapshot = "";
    private int rows, left, panelWidth, labelWidth;
    private static final int LIST_TOP = 45, ROW_HEIGHT = 22;
    private int listBottom;
    private TextFieldWidget renameField, searchField;
    private NbtCompound renaming;
    private int screenScale;
    private boolean draggingScroll;
    private int scrollGrabY;

    public SharedSchematicsScreen(Screen parent) { this.parent = parent; }
    public void init(Minecraft mc, int width, int height) {
        int configured = MaLiLibConfigs.Generic.CUSTOM_SCREEN_SCALE.getIntegerValue();
        screenScale = configured > 0 ? configured : new Window(mc).getScale();
        super.init(mc, (int) Math.ceil((double) mc.width / screenScale), (int) Math.ceil((double) mc.height / screenScale));
    }
    public void init() {
        listBottom = height - 29;
        rows = Math.max(1, Math.min(64, (listBottom - LIST_TOP) / ROW_HEIGHT)); sharing.pageSize = rows;
        left = 10; panelWidth = width - 20;
        searchField = new TextFieldWidget(1, textRenderer, left + 4, 30, panelWidth - 8, 12);
        searchField.setHasBorder(false); searchField.setMaxLength(96); searchField.setText(sharing.search); searchField.setFocused(true);
        renameField = null; renaming = null; sharing.showWindow(); sharing.refresh(); rebuild();
        draggingScroll = false;
    }
    private void rebuild() {
        widgets.clear();
        int y = LIST_TOP;
        for (NbtCompound entry : sharing.pageEntries.subList(0, Math.min(rows, sharing.pageEntries.size()))) {
            final String id = entry.getString("Id");
            GenericButton[] actions = {
                GenericButton.create(20, "Load", () -> sharing.load(id)),
                GenericButton.create(20, "Update", () -> sharing.share(id)),
                GenericButton.create(20, "Rename", () -> openRename(entry)),
                GenericButton.create(20, "Remove", () -> sharing.delete(id))
            };
            int right = left + panelWidth - (sharing.total > rows ? 12 : 0);
            for (int i = actions.length - 1; i >= 0; i--) {
                GenericButton button = actions[i]; right -= button.getWidth(); button.setPosition(right, y); right -= 4;
                final int action = i;
                button.setEnabledStatusSupplier(() -> sharing.enabled && !sharing.busy() && (action == 0 ? minecraft.player != null && minecraft.player.dimension == entry.getInt("Dimension") : entry.getBoolean("CanManage") && (action != 1 || DataManager.getSchematicPlacementManager().getSelectedSchematicPlacement() != null)));
                widgets.add(button);
            }
            actions[1].addHoverStrings("Replace this share with the selected Litematica placement");
            labelWidth = Math.max(1, right - left); y += ROW_HEIGHT;
        }
        int navY = height - 24;
        addButton(8, navY, sharing.busy() ? "Cancel" : "Refresh", () -> { if (sharing.busy()) { sharing.cancel(); sharing.status = "Transfer cancelled"; } else sharing.refresh(); }, () -> sharing.enabled || sharing.busy());
        GenericButton menu = GenericButton.create(20, "Litematica Main Menu", () -> minecraft.openScreen(parent));
        menu.setPosition(width - menu.getWidth() - 8, navY); widgets.add(menu);
    }
    private int addButton(int x, int y, String text, malilib.listener.EventListener action, java.util.function.BooleanSupplier enabled) {
        GenericButton button = GenericButton.create(20, text, action); button.setPosition(x, y); button.setEnabledStatusSupplier(enabled); widgets.add(button); return button.getRight() + 4;
    }
    private void openRename(NbtCompound entry) {
        renaming = entry.copy(); int fieldWidth = Math.min(280, width - 32);
        renameField = new TextFieldWidget(0, textRenderer, (width - fieldWidth) / 2, height / 2 - 10, fieldWidth, 20);
        renameField.setMaxLength(96); renameField.setText(entry.getString("Name")); renameField.setFocused(true);
        widgets.clear();
        addButton(renameField.x, renameField.y + 30, "Rename", this::confirmRename, () -> sharing.enabled && !sharing.busy());
        addButton(renameField.x + 80, renameField.y + 30, "Cancel", this::closeRename, () -> true);
    }
    private void confirmRename() { if (sharing.rename(renaming.getString("Id"), renaming.getLong("Revision"), renameField.getText())) closeRename(); }
    private void closeRename() { renameField = null; renaming = null; rebuild(); }
    public void tick() {
        if (renameField != null) { renameField.tick(); return; }
        searchField.tick();
        if (!sharing.search.equals(searchField.getText())) { sharing.search = searchField.getText(); sharing.offset = 0; sharing.showWindow(); }
        String current = sharing.enabled + ":" + sharing.busy() + ":" + sharing.offset + ":" + sharing.total + sharing.pageEntries.toString();
        if (!current.equals(snapshot)) { snapshot = current; rebuild(); }
    }
    public void render(int mouseX, int mouseY, float partialTicks) {
        RenderUtils.setupScaledScreenRendering(screenScale);
        try {
            mouseX = Mouse.getX() * width / minecraft.width;
            mouseY = height - Mouse.getY() * height / minecraft.height - 1;
            fill(0, 0, width, height, 0xb0000000);
            drawString(textRenderer, "Litematica - Shared Schematics", 7, 2, 0xffffff);
            if (renameField == null) {
                fill(8, 27, width - 8, 28, 0xffb0b0b0);
                fill(8, listBottom + 1, width - 8, listBottom + 2, 0xffb0b0b0);
                fill(8, 27, 9, listBottom + 2, 0xffb0b0b0);
                fill(width - 9, 27, width - 8, listBottom + 2, 0xffb0b0b0);
                fill(left + 2, 29, left + panelWidth - 2, 43, 0x80000000);
                fill(left + 2, 42, left + panelWidth - 2, 43, searchField.isFocused() ? 0xffaaaaaa : 0xff555555);
                searchField.render();
                if (searchField.getText().isEmpty()) drawString(textRenderer, "Search schematics...", searchField.x, searchField.y, 0xb0b0b0);
                int y = LIST_TOP + 6, index = sharing.offset;
                for (NbtCompound entry : sharing.pageEntries.subList(0, Math.min(rows, sharing.pageEntries.size()))) {
                    fill(left, y - 6, left + panelWidth - (sharing.total > rows ? 12 : 0), y + 16, (index++ & 1) == 0 ? 0xa0404040 : 0xa0000000);
                    String label = entry.getString("Name") + " — " + entry.getString("Author") + " (" + dimensionName(entry.getInt("Dimension")) + ")";
                    drawString(textRenderer, textRenderer.trim(label, Math.max(1, labelWidth - 6)), left + 4, y, 0xffffff); y += ROW_HEIGHT;
                }
                if (sharing.total > rows) {
                    int x = left + panelWidth - 8, top = scrollTop();
                    fill(x, LIST_TOP, x + 8, listBottom, 0x80000000);
                    fill(x + 1, top, x + 7, top + scrollHeight(), draggingScroll ? 0xffdddddd : 0xff888888);
                }
            } else {
                drawCenteredString(textRenderer, "Rename shared schematic", width / 2, renameField.y - 20, 0xffffff);
                renameField.render();
            }
            int hovered = -1;
            for (GenericButton button : widgets) if (button.isMouseOver(mouseX, mouseY)) hovered = button.getId();
            ScreenContext context = new ScreenContext(mouseX, mouseY, hovered, true);
            GlStateManager.color4f(1, 1, 1, 1);
            for (GenericButton button : widgets) { button.updateWidgetState(); button.renderAt(button.getX(), button.getY(), 0, context); }
            for (GenericButton button : widgets) button.postRenderHovered(context);
        } finally { RenderUtils.setupScaledScreenRendering(new Window(minecraft).getScale()); }
    }
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (renameField == null && mouseButton == 0 && sharing.total > rows && mouseX >= left + panelWidth - 8 && mouseX < left + panelWidth && mouseY >= LIST_TOP && mouseY < listBottom) {
            draggingScroll = true;
            scrollGrabY = mouseY >= scrollTop() && mouseY < scrollTop() + scrollHeight() ? mouseY - scrollTop() : scrollHeight() / 2;
            scrollToMouse(mouseY, true); return;
        }
        if (renameField != null) renameField.mouseClicked(mouseX, mouseY, mouseButton);
        else searchField.mouseClicked(mouseX, mouseY, mouseButton);
        for (GenericButton button : new ArrayList<>(widgets)) if (button.tryMouseClick(mouseX, mouseY, mouseButton)) break;
    }
    public void handleMouse() {
        super.handleMouse();
        int wheel = Mouse.getEventDWheel();
        int x = Mouse.getEventX() * width / minecraft.width, y = height - Mouse.getEventY() * height / minecraft.height - 1;
        if (wheel != 0 && renameField == null && x >= left && x < left + panelWidth && y >= LIST_TOP && y < listBottom) scrollTo(sharing.offset - Integer.signum(wheel), true);
    }
    protected void mouseDragged(int mouseX, int mouseY, int button, long elapsed) {
        if (draggingScroll && button == 0) scrollToMouse(mouseY, false);
    }
    protected void mouseReleased(int mouseX, int mouseY, int button) {
        if (draggingScroll && button == 0) { scrollToMouse(mouseY, true); draggingScroll = false; }
        super.mouseReleased(mouseX, mouseY, button);
    }
    private static String dimensionName(int dimension) {
        switch (dimension) {
            case 0: return "Overworld";
            case -1: return "Nether";
            case 1: return "The End";
            default: return "Dimension " + dimension;
        }
    }
    private int scrollMaximum() { return Math.max(0, sharing.total - rows); }
    private int scrollHeight() { return Math.max(12, (listBottom - LIST_TOP) * rows / sharing.total); }
    private int scrollTop() { return LIST_TOP + (listBottom - LIST_TOP - scrollHeight()) * Math.min(sharing.offset, scrollMaximum()) / Math.max(1, scrollMaximum()); }
    private void scrollToMouse(int mouseY, boolean force) {
        if (sharing.total <= rows) { draggingScroll = false; return; }
        int travel = listBottom - LIST_TOP - scrollHeight();
        scrollTo(Math.round((float) (mouseY - LIST_TOP - scrollGrabY) * scrollMaximum() / travel), force);
    }
    private void scrollTo(int offset, boolean force) {
        if (renameField != null || !sharing.enabled) return;
        int maximum = scrollMaximum();
        int bounded = Math.max(0, Math.min(maximum, offset));
        if (bounded == sharing.offset) return;
        sharing.offset = bounded; sharing.showWindow();
    }
    protected void keyPressed(char typedChar, int keyCode) {
        if (renameField != null) {
            if (keyCode == 1) closeRename(); else if (keyCode == 28 || keyCode == 156) confirmRename(); else renameField.keyPressed(typedChar, keyCode);
        } else if (keyCode == 1) minecraft.openScreen(parent);
        else if (searchField.keyPressed(typedChar, keyCode)) { sharing.search = searchField.getText(); sharing.offset = 0; sharing.showWindow(); rebuild(); }
        else super.keyPressed(typedChar, keyCode);
    }
    public boolean shouldPauseGame() { return false; }
}
