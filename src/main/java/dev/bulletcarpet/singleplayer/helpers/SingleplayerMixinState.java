package dev.bulletcarpet.singleplayer.helpers;

import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.monster.EntityShulker;
import net.minecraft.world.biome.Biome;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SingleplayerMixinState {
    public static final Logger LOGGER = LogManager.getLogger("Kisde-Carpet");

    public static final ThreadLocal<Boolean> IGNORE_CHEST_OBSTRUCTION = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return Boolean.FALSE;
        }
    };

    public static final Set<String> BLOCKED_CHEAT_COMMANDS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("gamemode", "tp", "teleport", "give", "setblock", "summon"))
    );

    public static final List<Biome.SpawnListEntry> SHULKER_SPAWN =
            Collections.singletonList(new Biome.SpawnListEntry(EntityShulker.class, 10, 4, 4));

    public static final List<Biome.SpawnListEntry> HUSK_SPAWN =
            Collections.singletonList(new Biome.SpawnListEntry(EntityHusk.class, 10, 4, 4));

    private SingleplayerMixinState() {
    }
}
