package ua.altherra.drones.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Поки дивишся з дрона, рука з предметом не малюється — інакше предмет у руці закриває огляд камери. */
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
	private void altherra$noHandOnDrone(CallbackInfo ci) {
		if (ua.altherra.drones.DroneClientHook.isDrone(Minecraft.getInstance().getCameraEntity())) ci.cancel();
	}
}
