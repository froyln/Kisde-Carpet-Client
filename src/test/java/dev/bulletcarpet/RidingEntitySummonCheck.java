package dev.bulletcarpet;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.vehicle.RideableMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import sun.misc.Unsafe;

public final class RidingEntitySummonCheck {
    private static void set(Entity entity, String name, Object value) throws Exception {
        Field field = Entity.class.getDeclaredField(name); field.setAccessible(true); field.set(entity, value);
    }
    private static PigEntity pig() throws Exception {
        Field field = Unsafe.class.getDeclaredField("theUnsafe"); field.setAccessible(true);
        PigEntity pig = (PigEntity) ((Unsafe) field.get(null)).allocateInstance(PigEntity.class);
        set(pig, "passengers", new ArrayList<Entity>());
        return pig;
    }
    public static void main(String[] args) throws Exception {
        net.minecraft.Bootstrap.init();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos anchor = new BlockPos(-12, 63, 8);
            ItemFrameEntity frame = new ItemFrameEntity(null, anchor, facing);
            frame.setSilent(true);
            NbtCompound original = new NbtCompound();
            frame.writeCustomNbt(original);
            original.put("Item", new ItemStack(Items.STICK).writeNbt(new NbtCompound()));
            original.putByte("ItemRotation", (byte) 5);
            frame.readCustomNbt(original);

            String summon = RidingEntitySummon.command(frame);
            String prefix = "/summon minecraft:item_frame -12 63 8 ";
            if (!summon.startsWith(prefix)) throw new AssertionError("Wrong frame attachment coordinates: " + summon);
            NbtCompound pasted = SnbtParser.parse(summon.substring(prefix.length()));
            if (!original.get("Facing").equals(pasted.get("Facing"))
                    || !original.get("Item").equals(pasted.get("Item"))
                    || pasted.getByte("ItemRotation") != 5
                    || pasted.getInt("TileX") != -12 || pasted.getInt("TileY") != 63 || pasted.getInt("TileZ") != 8) {
                throw new AssertionError("Lost item frame data: " + summon);
            }
        }
        RideableMinecartEntity cart = new RideableMinecartEntity(null, 10.5, 64, -2.5);
        String bare = RidingEntitySummon.command(cart);
        if (!"/summon minecraft:minecart 10.500000 64.000000 -2.500000".equals(bare)) throw new AssertionError("Bare summon changed");
        PigEntity pig = pig(); set(cart, "passengers", Arrays.<Entity>asList(pig)); set(pig, "mount", cart);
        if (RidingEntitySummon.command(pig) != null) throw new AssertionError("Rider summoned separately");
        String command = RidingEntitySummon.command(cart);
        NbtCompound data = SnbtParser.parse(command.substring(command.indexOf('{')));
        if (!"minecraft:pig".equals(data.getList("Passengers", 10).getCompound(0).getString("id"))) throw new AssertionError("Lost mounted pig");
        if (command.length() > 256 || command.contains("UUID") || command.contains("Items")) throw new AssertionError("Unexpected summon data");
        PigEntity nested = pig(); set(pig, "passengers", Arrays.<Entity>asList(nested));
        command = RidingEntitySummon.command(cart);
        data = SnbtParser.parse(command.substring(command.indexOf('{')));
        if (data.getList("Passengers", 10).getCompound(0).getList("Passengers", 10).size() != 1) throw new AssertionError("Nested mount lost");
        ArrayList<Entity> passengers = new ArrayList<>();
        for (int i = 0; i < 20; i++) passengers.add(pig());
        set(cart, "passengers", passengers);
        try { RidingEntitySummon.command(cart); throw new AssertionError("Oversize command silently truncated"); }
        catch (IllegalArgumentException expected) { }
        System.out.println("PASS item frame data, mounted pig and nested passenger summon, standalone rider exclusion, unchanged bare summon and explicit length limit");
    }
}
