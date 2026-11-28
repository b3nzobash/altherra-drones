package ua.altherra.drones.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Гра не малює власного гравця, коли камера не на ньому. Поки дивишся з дрона, своє тіло на місці пілота має бути видно.
 * Перевірку «це локальний гравець» на цей час вимикаємо.
 */
@Mixin(LevelExtractor.class)
abstract class LevelExtractorMixin {
	/** Модель власного дрона пілот не бачить — інакше вона навколо камери закриває огляд. */
	@Inject(method = "isEntityVisible", at = @At("HEAD"), cancellable = true)
	private void altherra$hideOwnDrone(net.minecraft.world.entity.Entity entity, net.minecraft.client.renderer.culling.Frustum frustum,
			double x, double y, double z, float partialTick, long time, CallbackInfoReturnable<Boolean> cir) {
		Minecraft mc = Minecraft.getInstance();
		if (ua.altherra.drones.DroneClientHook.isOwnDroneModel(entity, mc.getCameraEntity())) cir.setReturnValue(false);
		// У прицілі Javelin своє тіло з трубою не малюємо: моди на кшталт First-person Model показують його від першої особи,
		// і піднята до ока рука закриває пів екрана.
		else if (entity == mc.player && mc.options.getCameraType().isFirstPerson() && ua.altherra.drones.JavelinFx.aiming(mc.player)) cir.setReturnValue(false);
	}

	@ModifyExpressionValue(method = "extractVisibleEntities", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/client/player/LocalPlayer"))
	private boolean altherra$showPilotBody(boolean isLocalPlayer) {
		return isLocalPlayer && !ua.altherra.drones.DroneClientHook.isDrone(Minecraft.getInstance().getCameraEntity());
	}
}
