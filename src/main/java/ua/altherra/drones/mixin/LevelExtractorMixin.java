package ua.altherra.drones.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Гра не малює власного гравця, коли камера не на ньому. Поки дивишся з дрона, своє тіло на місці пілота має бути видно.
 * Перевірку «це локальний гравець» на цей час вимикаємо.
 */
@Mixin(LevelExtractor.class)
abstract class LevelExtractorMixin {
	@ModifyExpressionValue(method = "extractVisibleEntities", at = @At(value = "CONSTANT", args = "classValue=net/minecraft/client/player/LocalPlayer"))
	private boolean altherra$showPilotBody(boolean isLocalPlayer) {
		return isLocalPlayer && !ua.altherra.drones.DroneClientHook.isDrone(Minecraft.getInstance().getCameraEntity());
	}
}
