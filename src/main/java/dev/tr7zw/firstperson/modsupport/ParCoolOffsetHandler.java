package dev.tr7zw.firstperson.modsupport;

import com.alrex.parcool.client.animation.system.AnimatableModelPart;
import com.alrex.parcool.client.animation.system.BlendingModelTransform;
import com.alrex.parcool.client.animation.system.PlayerAnimator;
import com.alrex.parcool.client.animation.system.data.Transform;

import dev.tr7zw.firstperson.api.PlayerOffsetHandler;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Keeps the First Person camera attached to the animated body while a ParCool
 * animation is playing. ParCool rotates and translates the complete body around
 * the player model pivot (0, 0.9, 0). Without compensation the rendered body
 * would rotate away from the stationary first-person camera, which looks like
 * the camera "leaving" the torso. This handler shifts the rendered model by the
 * inverse displacement of the animated eye point, so the head/torso stays
 * anchored to the camera while the limbs and body pose play normally.
 * <p>
 * This class references ParCool types directly and is only loaded/registered
 * when ParCool is installed (see {@link ModSupportLoader}).
 */
public class ParCoolOffsetHandler implements PlayerOffsetHandler {

    private static final float PIVOT_Y = 0.9f;

    @Override
    public Vec3 applyOffset(AbstractClientPlayer entity, float delta, Vec3 original, Vec3 current) {
        if (!ParCoolCompat.shouldUseFullBodyInFirstPerson() || entity == null || entity.isFallFlying()) {
            return current;
        }
        PlayerAnimator animator = PlayerAnimator.get(entity);
        if (animator == null) {
            return current;
        }
        BlendingModelTransform transform = animator.getCurrentTransformation();
        if (transform == null) {
            return current;
        }
        Transform body = transform.transformation().transforms().get(AnimatableModelPart.BODY);
        if (body == null) {
            return current;
        }
        if (!transform.isOverwriting()) {
            body = Transform.NO_TRANSFORMATION.morph(body, transform.blendFactor(), true);
        }

        float eyeHeight = entity.getEyeHeight();
        // Apply ParCool's body transform to the local eye point around the model pivot.
        Vector3f animatedEye = new Vector3f(0f, eyeHeight - PIVOT_Y, 0f);
        Quaternionf rotation = new Quaternionf(body.rotation()).normalize();
        rotation.transform(animatedEye);
        animatedEye.y += PIVOT_Y;
        animatedEye.x += body.translation().x();
        animatedEye.y += body.translation().y();
        animatedEye.z += body.translation().z();

        float dx = -animatedEye.x;
        float dy = eyeHeight - animatedEye.y;
        float dz = -animatedEye.z;
        if (Math.abs(dx) < 1e-5f && Math.abs(dy) < 1e-5f && Math.abs(dz) < 1e-5f) {
            return current;
        }

        float bodyYaw = Mth.rotLerp(delta, entity.yBodyRotO, entity.yBodyRot);
        Quaternionf yawRotation = new Quaternionf().rotationY((float) Math.toRadians(180.0F - bodyYaw));
        Vector3f worldDelta = yawRotation.transform(new Vector3f(dx, dy, dz));
        return current.add(worldDelta.x(), worldDelta.y(), worldDelta.z());
    }

}
