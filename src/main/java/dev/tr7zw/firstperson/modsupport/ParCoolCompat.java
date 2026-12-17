package dev.tr7zw.firstperson.modsupport;

import dev.tr7zw.firstperson.FirstPersonModelCore;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/**
 * Runtime bridge between the First Person body renderer and ParCool.
 * <p>
 * ParCool normally computes its animations for the vanilla first person camera,
 * which scales the pose down ({@code fpv_blend}) and moves the missing body pose
 * into camera rotations. First Person actually renders the full third person
 * model while the camera is in first person, so ParCool should use the full body
 * transformation instead. The actual switch lives in the optional
 * {@code ParCoolPlayerAnimatorMixin}; this class only holds the shared state and
 * the guard conditions.
 */
public final class ParCoolCompat {

    private static volatile boolean available = false;
    private static volatile boolean localPlayerAnimating = false;
    private static final ThreadLocal<Boolean> CHECKING_FPM = ThreadLocal.withInitial(() -> false);

    private ParCoolCompat() {
    }

    public static void enable() {
        available = true;
    }

    public static boolean isAvailable() {
        return available;
    }

    /**
     * True when First Person is currently replacing the vanilla first person view
     * with the rendered body of the local player and the ParCool integration is
     * enabled. In that case ParCool must be told that it is effectively rendering
     * a third person model, even though the camera is in first person.
     */
    public static boolean shouldUseFullBodyInFirstPerson() {
        if (!isEnabledForClient()) {
            return false;
        }
        return true;
    }

    /**
     * Whether ParCool is actively transforming the local player's model. This is
     * updated once per frame from ParCool's animator and is false while ParCool is
     * absent or its animation is disabled/idle.
     */
    public static boolean isAnimatingLocalPlayer(Player player) {
        if (!available || !localPlayerAnimating || player == null) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || player != mc.player) {
            return false;
        }
        return isEnabledForClient();
    }

    public static void setLocalPlayerAnimating(boolean animating) {
        localPlayerAnimating = animating;
    }

    private static boolean isEnabledForClient() {
        if (!available || CHECKING_FPM.get()) {
            return false;
        }
        CHECKING_FPM.set(true);
        try {
            FirstPersonModelCore instance = FirstPersonModelCore.instance;
            if (instance == null || !instance.isEnabled() || instance.getConfig() == null) {
                return false;
            }
            if (!instance.getConfig().parCoolCompat) {
                return false;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.player == null || mc.options == null) {
                return false;
            }
            if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
                return false;
            }
            if (mc.getCameraEntity() != mc.player) {
                return false;
            }
            return instance.getLogicHandler() != null && instance.getLogicHandler().shouldApplyThirdPerson(false);
        } finally {
            CHECKING_FPM.set(false);
        }
    }

}
