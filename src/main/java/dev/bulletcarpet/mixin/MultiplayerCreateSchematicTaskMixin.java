package dev.bulletcarpet.mixin;

import fi.dy.masa.litematica.task.MultiplayerCreateSchematicTask;
import fi.dy.masa.litematica.selection.AreaSelection;
import fi.dy.masa.litematica.schematic.ISchematic;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextComponentString;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;
import java.util.function.Consumer;

@Mixin(value = MultiplayerCreateSchematicTask.class, remap = false)
public abstract class MultiplayerCreateSchematicTaskMixin implements dev.bulletcarpet.CaptureHeartbeat {
    @Unique private static final long bulletcarpet$timeoutNanos = 60_000_000_000L;
    @Unique private long bulletcarpet$startedAt;

    @ModifyVariable(method = "<init>", at = @At(value = "INVOKE",
            target = "Lfi/dy/masa/litematica/selection/AreaSelection;getEffectiveOrigin", remap = false), argsOnly = true, ordinal = 0, require = 1, remap = false)
    private AreaSelection bulletcarpet$refreshCaptureOrigin(AreaSelection selection) {
        return dev.bulletcarpet.LiteModBulletCarpet.refreshCaptureOrigin(selection);
    }

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void bulletcarpet$startTimeout(AreaSelection selection, UUID taskId, Consumer<ISchematic> consumer, CallbackInfo ci) {
        this.bulletcarpet$startedAt = System.nanoTime();
    }

    @Override
    public void refreshCaptureTimeout() {
        this.bulletcarpet$startedAt = System.nanoTime();
    }

    @Redirect(method = "readEntities", at = @At(value = "INVOKE",
            target = "Lfi/dy/masa/malilib/util/game/wrap/NbtWrap;remove", remap = false), require = 1, remap = false)
    private void bulletcarpet$keepEntityPosition(NBTTagCompound tag, String key) {
        // The native file writer does not restore Pos before serializing entity NBT.
    }

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private void bulletcarpet$expireTimedOutRequest(CallbackInfoReturnable<Boolean> cir) {
        if (this.bulletcarpet$startedAt == 0L || System.nanoTime() - this.bulletcarpet$startedAt < bulletcarpet$timeoutNanos) return;
        ((MultiplayerCreateSchematicTask) (Object) this).stop();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.player != null) minecraft.player.sendMessage(new TextComponentString("[Kisde-Carpet] Server schematic capture timed out"));
        cir.setReturnValue(true);
    }
}
