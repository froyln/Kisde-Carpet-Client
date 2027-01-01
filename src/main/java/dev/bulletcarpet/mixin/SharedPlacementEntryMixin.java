package dev.bulletcarpet.mixin;

import dev.bulletcarpet.LiteModBulletCarpet;
import dev.bulletcarpet.SharedSchematics;
import litematica.gui.util.LitematicaIcons;
import litematica.gui.widget.list.entry.SchematicPlacementEntryWidget;
import litematica.schematic.placement.SchematicPlacement;
import malilib.gui.widget.IconWidget;
import malilib.gui.widget.button.GenericButton;
import malilib.gui.widget.list.entry.BaseDataListEntryWidget;
import malilib.gui.widget.list.entry.DataListEntryWidgetData;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SchematicPlacementEntryWidget.class, remap = false)
public abstract class SharedPlacementEntryMixin extends BaseDataListEntryWidget<SchematicPlacement> {
    @Shadow @Final protected GenericButton toggleEnabledButton;
    @Shadow protected boolean sortMode;
    @Shadow @Final protected IconWidget lockedIcon;
    @Shadow @Final protected IconWidget modificationNoticeIcon;
    @Shadow protected int buttonsStartX;
    @Shadow protected abstract boolean useIconButtons();
    @Unique private GenericButton kisde$shareButton;

    protected SharedPlacementEntryMixin(SchematicPlacement data, DataListEntryWidgetData widgetData) { super(data, widgetData); }
    @Inject(method = "reAddSubWidgets", at = @At("RETURN"), remap = false)
    private void kisde$addShare(CallbackInfo ci) {
        if (sortMode || !LiteModBulletCarpet.serverHasChannel(SharedSchematics.CHANNEL)) return;
        if (kisde$shareButton == null) {
            kisde$shareButton = useIconButtons() ? GenericButton.create(20, 20, LitematicaIcons.SCHEMATIC_VCS) : GenericButton.create(20, "Share");
            kisde$shareButton.setActionListener(() -> {
                SchematicPlacement placement = getData();
                // A disabled placement has not read its schematic file yet
                if (!placement.isSchematicLoaded() && placement.getSchematicFile() != null) placement.loadAndSetSchematicFromFile(placement.getSchematicFile());
                SharedSchematics.INSTANCE.share(null, placement);
            });
            kisde$shareButton.addHoverStrings("Share this placement with the server");
            kisde$shareButton.setEnabledStatusSupplier(() -> SharedSchematics.INSTANCE.enabled && !SharedSchematics.INSTANCE.busy());
        }
        addWidget(kisde$shareButton);
    }
    @Inject(method = "updateSubWidgetPositions", at = @At("RETURN"), remap = false)
    private void kisde$positionShare(CallbackInfo ci) {
        if (sortMode || kisde$shareButton == null) return;
        kisde$shareButton.setRight(toggleEnabledButton.getX() - 1);
        kisde$shareButton.centerVerticallyInside(this);
        int shift = kisde$shareButton.getWidth() + 1;
        lockedIcon.setX(lockedIcon.getX() - shift);
        modificationNoticeIcon.setX(modificationNoticeIcon.getX() - shift);
        buttonsStartX -= shift;
    }
}
