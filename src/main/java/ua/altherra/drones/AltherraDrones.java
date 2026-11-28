package ua.altherra.drones;

import net.fabricmc.api.ClientModInitializer;

/** Altherra Drones — клієнтська частина FPV-дронів сервера Altherra: модель, звук, FPV-картинка, плавна камера. */
public final class AltherraDrones implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		DroneClient.register();
		DroneFx.register();
		JavelinFx.register();
		JavelinNet.register();
	}
}
