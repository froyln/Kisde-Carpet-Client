package dev.bulletcarpet.mixin;

import dev.bulletcarpet.LiteModBulletCarpet;
import litematica.network.SchematicSavePacketHandler;
import litematica.schematic.ISchematic;
import litematica.schematic.util.SchematicCreationUtils;
import litematica.schematic.util.SchematicSaveSettings;
import litematica.selection.AreaSelection;
import net.minecraft.client.Minecraft;
import net.minecraft.text.LiteralText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SchematicCreationUtils.class, remap = false)
public abstract class SchematicCreationUtilsMixin {
    @Shadow private static void onInMemorySchematicCreated(ISchematic schematic, String name) {
        throw new AssertionError();
    }

    @ModifyVariable(method = {"createEmptySchematic", "createFromWorld"}, at = @At("HEAD"), argsOnly = true, ordinal = 0, remap = false)
    private static AreaSelection bulletcarpet$refreshCaptureOrigin(AreaSelection selection) {
        return LiteModBulletCarpet.refreshCaptureOrigin(selection);
    }

    @Inject(method = "saveInMemorySchematic", at = @At("HEAD"), cancellable = true, remap = false)
    private static void bulletcarpet$captureServerInMemory(String name, AreaSelection selection, CallbackInfoReturnable<Boolean> cir) {
        if (!LiteModBulletCarpet.canCaptureOnServer()) return;
        SchematicSaveSettings settings = new SchematicSaveSettings();
        settings.saveBlockEntities.setBooleanValue(LiteModBulletCarpet.canSaveInventories());
        settings.saveEntities.setBooleanValue(true);
        settings.saveBlockTicks.setBooleanValue(false);
        Minecraft.getInstance().player.sendMessage(new LiteralText("[Kisde-Carpet] Capturing server blocks, block entities and entities; scheduled ticks are excluded."));
        SchematicSavePacketHandler.INSTANCE.requestSchematicSaveAllAtOnce(selection, settings,
                schematic -> onInMemorySchematicCreated(schematic, name));
        cir.setReturnValue(true);
    }
}
