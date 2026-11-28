package ua.altherra.drones;

import net.minecraft.world.entity.Entity;

/** Публічний місток для міксина камери (сам DroneClient — у межах пакета). */
public final class DroneClientHook {
	private DroneClientHook() {
	}

	public static boolean isDrone(Entity e) {
		return DroneClient.isDrone(e);
	}

	/** Модель свого дрона, яку пілот не має бачити: дрон поруч із камерою, коли дивимося з дрона. */
	public static boolean isOwnDroneModel(Entity e, Entity camera) {
		return camera != null && e != camera && DroneClient.isDrone(camera) && DroneClient.isDrone(e)
				&& !DroneClient.state(e).equals("idle") && e.distanceToSqr(camera) < 6.25;
	}
}
