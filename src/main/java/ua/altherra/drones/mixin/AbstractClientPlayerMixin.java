package ua.altherra.drones.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Наближення в прицілі Javelin (як у підзорної труби, але слабше). */
@Mixin(AbstractClientPlayer.class)
abstract class AbstractClientPlayerMixin {
	@Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
	private void altherra$javelinZoom(boolean firstPerson, float effectScale, CallbackInfoReturnable<Float> cir) {
		if (firstPerson && ua.altherra.drones.JavelinFx.aiming((AbstractClientPlayer) (Object) this)) cir.setReturnValue(cir.getReturnValue() * 0.4f);
	}
}
