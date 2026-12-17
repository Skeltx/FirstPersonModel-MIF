package dev.tr7zw.firstperson.mixins.nea;

import dev.tr7zw.firstperson.modsupport.ParCoolCompat;
import dev.tr7zw.notenoughanimations.logic.PlayerTransformer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optional Not Enough Animations bridge. This mixin is only applied when NEA is
 * present (see {@code FirstPersonMixinPlugin}). NEA applies its animations to
 * the player model at the end of {@code PlayerModel.setupAnim}. While a ParCool
 * transformation is driving the local player, NEA would overwrite that pose, so
 * its model update is skipped for that frame. Vanilla and NEA animations keep
 * working normally whenever no ParCool animation is active.
 * <p>
 * Eating Animations does not need a hook here: it uses item model overrides
 * driven by item properties, so its eating sprites are rendered on the held
 * item in the First Person hand model as usual.
 */
@Mixin(value = PlayerTransformer.class, remap = false)
public class NotEnoughAnimationsTransformerMixin {

    @Inject(method = "updateModel", at = @At("HEAD"), cancellable = true, remap = false)
    private void firstperson$parCoolPosePriority(AbstractClientPlayer player, PlayerModel model, float partialTick,
            CallbackInfo targetCallback, CallbackInfo ci) {
        if (ParCoolCompat.isAnimatingLocalPlayer(player)) {
            ci.cancel();
        }
    }

}
