package dev.tr7zw.firstperson.mixins.parcool;

import com.alrex.parcool.client.animation.system.handle.AnimationSystemEventHandler;

import dev.tr7zw.firstperson.modsupport.ParCoolCompat;
import net.minecraftforge.client.event.ViewportEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Disables ParCool's built-in camera rotation while First Person is active;
 * {@code ParCoolCameraHandler} replaces it with a rotation derived from the
 * actual animated BODY + HEAD transform.
 */
@Mixin(value = AnimationSystemEventHandler.class, remap = false)
public class ParCoolAnimationEventHandlerMixin {

    @Inject(method = "onSetupCamera", at = @At("HEAD"), cancellable = true, remap = false)
    private static void firstperson$replaceCameraRotation(ViewportEvent.ComputeCameraAngles event, CallbackInfo ci) {
        if (ParCoolCompat.shouldUseFullBodyInFirstPerson()) {
            ci.cancel();
        }
    }

}
