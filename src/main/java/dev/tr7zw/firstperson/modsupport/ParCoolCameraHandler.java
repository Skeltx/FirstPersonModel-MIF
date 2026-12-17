package dev.tr7zw.firstperson.modsupport;

import com.alrex.parcool.client.animation.system.AnimatableModelPart;
import com.alrex.parcool.client.animation.system.BlendingModelTransform;
import com.alrex.parcool.client.animation.system.PlayerAnimator;
import com.alrex.parcool.client.animation.system.data.Transform;
import com.alrex.parcool.client.animation.system.math.MathUtil;
import com.alrex.parcool.client.animation.system.math.Vec3f;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraftforge.client.event.ViewportEvent;
import org.joml.Quaternionf;

/**
 * Applies ParCool's animated head orientation to the first-person camera while
 * First Person renders the body. The camera follows the complete BODY + HEAD
 * rotation of the animated model (instead of only ParCool's optional body
 * camera blend), while regular mouse look still works on top of it so the
 * player can move their head slightly during an action.
 * <p>
 * ParCool's own viewport handler is disabled while this handler is active to
 * avoid applying the rotation twice.
 */
public final class ParCoolCameraHandler {

    private ParCoolCameraHandler() {
    }

    public static void onSetupCamera(ViewportEvent.ComputeCameraAngles event) {
        if (!ParCoolCompat.shouldUseFullBodyInFirstPerson()) {
            return;
        }
        if (!(event.getCamera().getEntity() instanceof AbstractClientPlayer player)) {
            return;
        }
        PlayerAnimator animator = PlayerAnimator.get(player);
        if (animator == null) {
            return;
        }
        BlendingModelTransform transform = animator.getCurrentTransformation();
        if (transform == null) {
            return;
        }
        Transform body = transform.transformation().transforms().get(AnimatableModelPart.BODY);
        if (body == null) {
            return;
        }
        Transform head = transform.transformation().transforms().get(AnimatableModelPart.HEAD);
        float blend = transform.blendFactor();

        Quaternionf bodyRotation;
        Quaternionf headRotation = head != null ? new Quaternionf(head.rotation()).normalize() : new Quaternionf();
        if (!transform.isOverwriting()) {
            body = Transform.NO_TRANSFORMATION.morph(body, blend, true);
            headRotation = MathUtil.slerp(blend, new Quaternionf(), headRotation, true);
        }
        bodyRotation = new Quaternionf(body.rotation()).normalize();
        Quaternionf combined = new Quaternionf(bodyRotation).mul(headRotation).normalize();

        Vec3f cameraRotation = MathUtil.toCameraRotation(combined);
        event.setPitch(event.getPitch() + (float) Math.toDegrees(cameraRotation.x()));
        event.setYaw(event.getYaw() + (float) Math.toDegrees(cameraRotation.y()));
        event.setRoll(event.getRoll() - (float) Math.toDegrees(cameraRotation.z()));
    }

}
