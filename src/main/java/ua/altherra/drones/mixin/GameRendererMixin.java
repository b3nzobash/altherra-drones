package ua.altherra.drones.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Поки дивишся з дрона або в приціл Javelin, рука з предметом не малюється — інакше вона закриває огляд. */
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
	private void altherra$noHandOnDrone(CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (ua.altherra.drones.DroneClientHook.isDrone(mc.getCameraEntity())) ci.cancel();
		// У прицілі Javelin рука з трубою закриває огляд — як і з дрона, не малюємо її.
		else if (mc.options.getCameraType().isFirstPerson() && ua.altherra.drones.JavelinFx.aiming(mc.player)) ci.cancel();
	}
}
