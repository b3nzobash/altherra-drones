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
	/** Де ціль (з сервера 2.22+): рамка в прицілі ходить за нею. */
	static volatile boolean hasTarget;
	static volatile double tx, ty, tz;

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

	record Mode() implements CustomPacketPayload {
		static final Type<Mode> TYPE = new Type<>(Identifier.fromNamespaceAndPath("altherra", "javelin_mode"));
		static final StreamCodec<ByteBuf, Mode> CODEC = StreamCodec.unit(new Mode());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	/** Клавіша «змінити режим Javelin» (за замовчуванням R; змінюється в «Керуванні»).
	 * До 1.13.1 назва була javelin_mode, і в гравців збереглася помилкова «стрілка вгору», тому назва нова. */
	static final net.minecraft.client.KeyMapping MODE_KEY = new net.minecraft.client.KeyMapping("key.altherra.javelin_switch",
			com.mojang.blaze3d.platform.InputConstants.KEY_R, net.minecraft.client.KeyMapping.Category.register(Identifier.fromNamespaceAndPath("altherra", "altherra")));

	record Track(byte state, float progress, boolean has, double x, double y, double z) implements CustomPacketPayload {
		static final Type<Track> TYPE = new Type<>(Identifier.fromNamespaceAndPath("altherra", "javelin_track"));
		static final StreamCodec<ByteBuf, Track> CODEC = StreamCodec.composite(
				ByteBufCodecs.BYTE, Track::state, ByteBufCodecs.FLOAT, Track::progress, ByteBufCodecs.BOOL, Track::has,
				ByteBufCodecs.DOUBLE, Track::x, ByteBufCodecs.DOUBLE, Track::y, ByteBufCodecs.DOUBLE, Track::z, Track::new);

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
		PayloadTypeRegistry.serverboundPlay().register(Mode.TYPE, Mode.CODEC);
		net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(MODE_KEY);
		PayloadTypeRegistry.clientboundPlay().register(Lock.TYPE, Lock.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(Track.TYPE, Track.CODEC);
		ClientPlayNetworking.registerGlobalReceiver(Track.TYPE, (payload, ctx) -> {
			state = payload.state();
			progress = payload.progress();
			tx = payload.x();
			ty = payload.y();
			tz = payload.z();
			hasTarget = payload.has();
		});
		ClientPlayNetworking.registerGlobalReceiver(Lock.TYPE, (payload, ctx) -> {
			state = payload.state();
			progress = payload.progress();
		});
		// ЛКМ під час наведення — «пуск». Забираємо клік раніше за гру (вона його однаково проігнорувала б).
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (MODE_KEY.consumeClick()) {
				if (mc.player != null && (JavelinFx.isJavelin(mc.player.getMainHandItem()) || JavelinFx.isJavelin(mc.player.getOffhandItem()))
						&& ClientPlayNetworking.canSend(Mode.TYPE)) {
					ClientPlayNetworking.send(new Mode());
				}
			}
		});
		ClientTickEvents.START_CLIENT_TICK.register(mc -> {
			if (mc.player == null || !JavelinFx.aiming(mc.player)) {
				if (mc.player == null || !mc.player.isUsingItem()) {
					state = 0;
					hasTarget = false;
				}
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
