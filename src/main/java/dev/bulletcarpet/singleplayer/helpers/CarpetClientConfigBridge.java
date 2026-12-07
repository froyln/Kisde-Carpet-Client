package dev.bulletcarpet.singleplayer.helpers;

import dev.bulletcarpet.singleplayer.rules.SingleplayerCarpetSettings;

import java.lang.reflect.Field;

public final class CarpetClientConfigBridge {
    private static boolean checked = false;
    private static Class<?> configClass = null;

    private CarpetClientConfigBridge() {
    }

    private static Class<?> getConfigClass() {
        if (!checked) {
            checked = true;
            try {
                configClass = Class.forName("carpetclient.Config", false, CarpetClientConfigBridge.class.getClassLoader());
            } catch (Throwable ignored) {
                configClass = null;
            }
        }
        return configClass;
    }

    public static void syncAll() {
        Class<?> cls = getConfigClass();
        if (cls == null) {
            return;
        }
        setInt(cls, "pushLimit", SingleplayerCarpetSettings.pushLimit);
        setFloat(cls, "tickRate", TickSpeedHelper.tickrate);
        setBoolean(cls, "relaxedBlockPlacement", SingleplayerCarpetSettings.relaxedBlockPlacement);
        setBoolean(cls, "controlQCrafting", SingleplayerCarpetSettings.ctrlQCraftingFix);
        setBoolean(cls, "playerCollisions", !SingleplayerCarpetSettings.disablePlayerCollision);
        setBoolean(cls, "ignoreEntityWhenPlacing", SingleplayerCarpetSettings.blockPlacementIgnoreEntity || SingleplayerCarpetSettings.creativeNoClip);
        setBoolean(cls, "stackableShulkersPlayerInventory", SingleplayerCarpetSettings.stackableShulkersPlayerInventory);
    }

    public static void syncTickRate(float rate) {
        Class<?> cls = getConfigClass();
        if (cls != null) {
            setFloat(cls, "tickRate", rate);
        }
    }

    public static void resetDefaults() {
        Class<?> cls = getConfigClass();
        if (cls == null) {
            return;
        }
        setInt(cls, "pushLimit", 12);
        setFloat(cls, "tickRate", 20.0F);
        setBoolean(cls, "relaxedBlockPlacement", false);
        setBoolean(cls, "controlQCrafting", false);
        setBoolean(cls, "playerCollisions", true);
        setBoolean(cls, "ignoreEntityWhenPlacing", false);
        setBoolean(cls, "stackableShulkersPlayerInventory", false);
    }

    private static void setInt(Class<?> cls, String name, int value) {
        try {
            Field f = cls.getField(name);
            f.setInt(null, value);
        } catch (Throwable ignored) {
        }
    }

    private static void setFloat(Class<?> cls, String name, float value) {
        try {
            Field f = cls.getField(name);
            f.setFloat(null, value);
        } catch (Throwable ignored) {
        }
    }

    private static void setBoolean(Class<?> cls, String name, boolean value) {
        try {
            Field f = cls.getField(name);
            f.setBoolean(null, value);
        } catch (Throwable ignored) {
        }
    }
}
