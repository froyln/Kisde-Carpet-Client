package dev.bulletcarpet.singleplayer.worldedit;

import com.sk89q.worldedit.Vector;
import com.sk89q.worldedit.entity.BaseEntity;
import com.sk89q.worldedit.entity.Entity;
import com.sk89q.worldedit.entity.metadata.EntityType;
import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldedit.world.NullWorld;
import javax.annotation.Nullable;
import net.minecraft.entity.Entities;
import net.minecraft.nbt.NbtCompound;
import java.lang.ref.WeakReference;

import static com.google.common.base.Preconditions.checkNotNull;

class CarpetEntity implements Entity {

    static final String FRAME_ATTACHMENT = "CarpetWorldEditFrameAttachment";
    private final WeakReference<net.minecraft.entity.Entity> entityRef;
    private final Vector frameSelectionPosition;

    CarpetEntity(net.minecraft.entity.Entity entity) {
        this(entity, null);
    }

    CarpetEntity(net.minecraft.entity.Entity entity, @Nullable Vector frameSelectionPosition) {
        checkNotNull(entity);
        this.entityRef = new WeakReference<net.minecraft.entity.Entity>(entity);
        this.frameSelectionPosition = frameSelectionPosition;
    }

    @Override
    public BaseEntity getState() {
        net.minecraft.entity.Entity entity = entityRef.get();
        if (entity != null) {
            String id = Entities.getName(entity);
            if (id != null) {
                NbtCompound tag = new NbtCompound();
                entity.writeNbtWithoutId(tag);
                if (frameSelectionPosition != null) {
                    tag.putBoolean(FRAME_ATTACHMENT, true);
                }
                return new BaseEntity(id, NBTConverter.fromNative(tag));
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    @Override
    public Location getLocation() {
        net.minecraft.entity.Entity entity = entityRef.get();
        if (entity != null) {
            Vector position = frameSelectionPosition != null ? frameSelectionPosition
                    : new Vector(entity.x, entity.y, entity.z);
            float yaw = entity.yaw;
            float pitch = entity.pitch;

            return new Location(CarpetAdapter.adapt(entity.world), position, yaw, pitch);
        } else {
            return new Location(NullWorld.getInstance());
        }
    }

    @Override
    public Extent getExtent() {
        net.minecraft.entity.Entity entity = entityRef.get();
        if (entity != null) {
            return CarpetAdapter.adapt(entity.world);
        } else {
            return NullWorld.getInstance();
        }
    }

    @Override
    public boolean remove() {
        net.minecraft.entity.Entity entity = entityRef.get();
        if (entity != null) {
            entity.remove();
        }
        return true;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    @Override
    public <T> T getFacet(Class<? extends T> cls) {
        net.minecraft.entity.Entity entity = entityRef.get();
        if (entity != null) {
            if (EntityType.class.isAssignableFrom(cls)) {
                return (T) new CarpetEntityType(entity);
            } else {
                return null;
            }
        } else {
            return null;
        }
    }
}
