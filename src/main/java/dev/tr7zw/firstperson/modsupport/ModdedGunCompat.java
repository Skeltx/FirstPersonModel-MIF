package dev.tr7zw.firstperson.modsupport;

import dev.tr7zw.firstperson.FirstPersonModelCore;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Handles modded firearms in first person. Gun mods such as TaCZ and Superb
 * Warfare draw their own first-person weapon view models and animations; those
 * look wrong as third-person items attached to the body model. While such a gun
 * is held, First Person steps back: the body/arms are hidden and the vanilla
 * hand pipeline is left enabled so the gun mod can draw its proper first-person
 * view.
 */
public final class ModdedGunCompat {

    private static final String TACZ_GUN = "com.tacz.guns.api.item.IGun";
    private static final String SUPERB_GUN = "com.atsuishio.superbwarfare.item.gun.GunItem";
    private static final Class<?> TACZ_GUN_CLASS = findClass(TACZ_GUN);
    private static final Class<?> SUPERB_GUN_CLASS = findClass(SUPERB_GUN);

    private ModdedGunCompat() {
    }

    private static Class<?> findClass(String name) {
        try {
            ClassLoader loader = ModdedGunCompat.class.getClassLoader();
            if (loader == null) {
                loader = Thread.currentThread().getContextClassLoader();
            }
            return Class.forName(name, false, loader);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean isEnabled() {
        FirstPersonModelCore instance = FirstPersonModelCore.instance;
        return instance != null && instance.getConfig() != null
                && instance.getConfig().hideHandsWithModdedGuns;
    }

    public static boolean isGun(ItemStack stack) {
        if (!isEnabled() || stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (TACZ_GUN_CLASS != null && TACZ_GUN_CLASS.isInstance(item)) {
            return true;
        }
        if (SUPERB_GUN_CLASS != null && SUPERB_GUN_CLASS.isInstance(item)) {
            return true;
        }
        // Fallbacks in case the mod's primary class is not visible through this class loader.
        String className = item.getClass().getName();
        return className.equals("com.tacz.guns.item.ModernKineticGunItem")
                || className.equals("com.tacz.guns.compat.kubejs.custom.KubeJSCustomGunItem")
                || className.startsWith("com.atsuishio.superbwarfare.item.gun.");
    }

}
