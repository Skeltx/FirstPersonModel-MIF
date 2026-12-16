package dev.tr7zw.firstperson.mixins.parcool;

import com.alrex.parcool.client.animation.system.AnimationProcessor;
import com.alrex.parcool.client.animation.system.BlendingModelTransform;
import com.alrex.parcool.client.animation.system.PlayerAnimator;

import dev.tr7zw.firstperson.modsupport.ParCoolCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Optional ParCool bridge. This mixin is only applied when ParCool is present
 * (see {@code FirstPersonMixinPlugin}). It covers every animation running
 * through ParCool's animation system, including animations registered by other
 * mods through ParCool's API or resource system.
 */
@Mixin(value = PlayerAnimator.class, remap = false)
public abstract class ParCoolPlayerAnimatorMixin {

    @Shadow
    @Final
    private AnimationProcessor animationProcessor;

    @Shadow
    public abstract BlendingModelTransform getCurrentTransformation();

    /**
     * Track whether the local player currently has an active ParCool
     * transformation. The First Person renderer uses this to avoid applying its
     * vanilla-only arm offset and item hiding on top of a ParCool pose.
     */
    @Inject(method = "onRenderTick", at = @At("RETURN"), remap = false)
    private void firstperson$trackLocalAnimation(float partialTick, CallbackInfo ci) {
        AbstractClientPlayer owner = animationProcessor.getOwner();
        if (owner != null && owner == Minecraft.getInstance().player) {
            ParCoolCompat.setLocalPlayerAnimating(getCurrentTransformation() != null);
        }
    }

    /**
     * First Person renders the full body model in first person, so ParCool's
     * "first person view" branch (reduced fpv blend and camera rotation instead of
     * body movement) must not be used. Reporting false makes ParCool compute and
     * apply the normal full body transformation, while the camera stays in first
     * person and the held item follows the animated arm.
     */
    @Inject(method = "isFirstPersonViewPlayer", at = @At("HEAD"), cancellable = true, remap = false)
    private void firstperson$useFullBodyAnimation(CallbackInfoReturnable<Boolean> cir) {
        if (ParCoolCompat.shouldUseFullBodyInFirstPerson()) {
            cir.setReturnValue(false);
        }
    }

}
