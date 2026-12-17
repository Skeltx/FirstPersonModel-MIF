package dev.tr7zw.firstperson.mixins.parcool;

import com.alrex.parcool.client.animation.system.WorkingAnimationSet;
import dev.tr7zw.firstperson.modsupport.ParCoolCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * First Person shows the full body model in first person, so ParCool's reduced
 * first-person blend factor ({@code fpv_blend}) must not shrink the body pose.
 * The method still receives {@code firstPersonView = true} from
 * {@code AnimationProcessor}, which is what keeps ParCool's camera rotation
 * calculation active; only the blend scaling inside this method is disabled.
 */
@Mixin(value = WorkingAnimationSet.class, remap = false)
public class ParCoolWorkingAnimationSetMixin {

    @ModifyVariable(method = "getCurrentBlendFactor", at = @At("HEAD"), argsOnly = true, index = 1, remap = false)
    private boolean firstperson$fullBodyBlend(boolean firstPersonView) {
        if (firstPersonView && ParCoolCompat.shouldUseFullBodyInFirstPerson()) {
            return false;
        }
        return firstPersonView;
    }

}
