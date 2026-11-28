package ua.altherra.drones;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Пакети Javelin із сервером Altherra (ті самі ідентифікатори й формат, що в ua.altherra.server.JavelinNet).
 * Сервер шле стан захоплення для прицілу; клієнт шле «пуск» по ЛКМ — поки затиснуто ПКМ, гра сама ЛКМ на сервер не передає.
 */
final class JavelinNet {
	/** 0 — немає, 1 — захоплення, 2 — захоплено. */
	static volatile int state;
	static volatile float progress;

	private JavelinNet() {
	}

	record Fire() implements CustomPacketPayload {
		static final Type<Fire> TYPE = new Type<>(Identifier.fromNamespaceAndPath("altherra", "javelin_fire"));
		static final StreamCodec<ByteBuf, Fire> CODEC = StreamCodec.unit(new Fire());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	record Lock(byte state, float progress) implements CustomPacketPayload {
		static final Type<Lock> TYPE = new Type<>(Identifier.fromNamespaceAndPath("altherra", "javelin_lock"));
		static final StreamCodec<ByteBuf, Lock> CODEC = StreamCodec.composite(ByteBufCodecs.BYTE, Lock::state, ByteBufCodecs.FLOAT, Lock::progress, Lock::new);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	static void register() {
		PayloadTypeRegistry.serverboundPlay().register(Fire.TYPE, Fire.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Lock.TYPE, Lock.CODEC);
		ClientPlayNetworking.registerGlobalReceiver(Lock.TYPE, (payload, ctx) -> {
			state = payload.state();
			progress = payload.progress();
		});
		// ЛКМ під час наведення — «пуск». Забираємо клік раніше за гру (вона його однаково проігнорувала б).
		ClientTickEvents.START_CLIENT_TICK.register(mc -> {
			if (mc.player == null || !JavelinFx.aiming(mc.player)) {
				if (mc.player == null || !mc.player.isUsingItem()) state = 0;
				return;
			}
			boolean clicked = false;
			while (mc.options.keyAttack.consumeClick()) clicked = true;
			if (clicked && ClientPlayNetworking.canSend(Fire.TYPE)) ClientPlayNetworking.send(new Fire());
		});
	}

	static boolean serverSupported() {
		return Minecraft.getInstance().getConnection() != null && ClientPlayNetworking.canSend(Fire.TYPE);
	}
}
