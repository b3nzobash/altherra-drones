package ua.altherra.drones;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/**
 * Звук і картинка FPV-дрона на клієнті:
 *  - безперервне дзижчання моторів, що йде за дроном і стає вищим і гучнішим зі швидкістю (чують усі поруч);
 *  - коли дивишся з дрона — екранна інформація як у FPV-окулярах: рамка, розгортка, приціл, висота, швидкість, курс, REC.
 */
final class DroneFx {
	private static final SoundEvent MOTOR = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("altherra", "drone.motor"));
	private static final Map<Integer, Motor> playing = new HashMap<>();
	private static Vec3 lastCamPos;
	private static double camSpeed;

	private DroneFx() {
	}

	static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (mc.level == null) {
				playing.clear();
				return;
			}
			playing.values().removeIf(AbstractTickableSoundInstance::isStopped);
			for (Entity e : mc.level.entitiesForRendering()) {
				if (DroneClient.isMotorSource(e) && !playing.containsKey(e.getId())) {
					Motor m = new Motor(e);
					playing.put(e.getId(), m);
					mc.getSoundManager().play(m);
				}
			}
			// Швидкість дрона, з якого дивимося, — для екранної інформації.
			Entity cam = mc.getCameraEntity();
			if (DroneClient.isDrone(cam)) {
				Vec3 p = cam.position();
				camSpeed = lastCamPos == null ? 0 : p.distanceTo(lastCamPos) * 20 * 3.6; // км/год
				lastCamPos = p;
			} else {
				lastCamPos = null;
			}
		});
		HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, Identifier.fromNamespaceAndPath("altherra", "fpv_osd"), DroneFx::osd);
	}

	/** Звук моторів, що слідує за дроном. */
	private static final class Motor extends AbstractTickableSoundInstance {
		private final Entity drone;
		private Vec3 last;

		Motor(Entity drone) {
			super(MOTOR, SoundSource.PLAYERS, RandomSource.create());
			this.drone = drone;
			this.looping = true;
			this.delay = 0;
			this.volume = 0.5f;
			this.pitch = 0.9f;
			this.x = drone.getX();
			this.y = drone.getY();
			this.z = drone.getZ();
		}

		@Override
		public void tick() {
			if (drone.isRemoved()) {
				stop();
				return;
			}
			Vec3 p = drone.position();
			double speed = last == null ? 0 : p.distanceTo(last); // блоків за тік
			last = p;
			x = p.x;
			y = p.y;
			z = p.z;
			float target = (float) Math.min(0.85 + speed * 1.6, 1.9);
			pitch += (target - pitch) * 0.25f;
			volume += ((float) Math.min(0.45 + speed * 0.8, 1.0) - volume) * 0.25f;
		}
	}

	// ---------- Екранна інформація FPV ----------

	private static void osd(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		Entity cam = mc.getCameraEntity();
		if (!DroneClient.isDrone(cam)) return;
		int w = g.guiWidth(), h = g.guiHeight();

		// Легкий зелений відтінок і лінії розгортки, як у аналогового відео FPV.
		g.fill(0, 0, w, h, 0x0E3CFF8C);
		for (int y = 0; y < h; y += 3) g.fill(0, y, w, y + 1, 0x14000000);
		// Затемнені краї (віньєтка).
		int edge = Math.max(8, w / 40);
		for (int i = 0; i < edge; i++) {
			int a = (int) (90 * (1 - i / (float) edge)) << 24;
			g.fill(i, i, w - i, i + 1, a);
			g.fill(i, h - i - 1, w - i, h - i, a);
			g.fill(i, i, i + 1, h - i, a);
			g.fill(w - i - 1, i, w - i, h - i, a);
		}

		// Сила перешкод: легкі завжди, з ~110 блоків від пілота наростають; біля 195 — майже суцільний «сніг».
		double dist = mc.player != null ? cam.position().distanceTo(mc.player.position()) : 0;
		float noise = (float) Math.max(0.06, Math.min(1.0, Math.pow(Math.max(0, dist - 110) / 85.0, 1.3)));
		boolean lost = dist > 195;
		interference(g, w, h, lost ? 1f : noise);

		int white = 0xFFE8FFF0;
		// Кутові рамки кадру.
		int m = 16, len = 18;
		for (int[] c : new int[][]{{m, m, 1, 1}, {w - m, m, -1, 1}, {m, h - m, 1, -1}, {w - m, h - m, -1, -1}}) {
			g.fill(Math.min(c[0], c[0] + c[2] * len), c[1], Math.max(c[0], c[0] + c[2] * len), c[1] + c[3], white);
			g.fill(c[0], Math.min(c[1], c[1] + c[3] * len), c[0] + c[2], Math.max(c[1], c[1] + c[3] * len), white);
		}
		// Приціл.
		int cx = w / 2, cy = h / 2;
		g.fill(cx - 10, cy, cx - 3, cy + 1, white);
		g.fill(cx + 4, cy, cx + 11, cy + 1, white);
		g.fill(cx, cy - 7, cx + 1, cy - 2, white);
		g.fill(cx, cy + 3, cx + 1, cy + 8, white);

		// Дані: висота, швидкість, курс, REC.
		var font = mc.font;
		long t = System.currentTimeMillis();
		if ((t / 600) % 2 == 0) {
			g.fill(m + 6, m + 8, m + 11, m + 13, 0xFFFF3B3B);
		}
		g.text(font, "REC", m + 14, m + 7, white, true);
		g.text(font, "ALTHERRA FPV", w - m - 6 - font.width("ALTHERRA FPV"), m + 7, white, true);
		String alt = "ALT " + (int) Math.floor(cam.getY()) + " м";
		String spd = "SPD " + (int) Math.round(camSpeed) + " км/год";
		String hdg = "HDG " + heading(mc.player != null ? mc.player.getYRot() : cam.getYRot());
		g.text(font, alt, m + 6, h - m - 30, white, true);
		g.text(font, spd, m + 6, h - m - 18, white, true);
		g.text(font, hdg, w - m - 6 - font.width(hdg), h - m - 18, white, true);

		// Сигнал: смужки, як у пульта.
		int bars = lost ? 0 : (int) Math.ceil((1 - noise) * 5);
		int bx = w - m - 6 - 5 * 5, by = m + 22;
		for (int i = 0; i < 5; i++) {
			int bh = 3 + i * 2;
			g.fill(bx + i * 5, by + 11 - bh, bx + i * 5 + 3, by + 11, i < bars ? white : 0x60FFFFFF);
		}
		g.text(font, "RSSI", bx - font.width("RSSI") - 4, by + 3, bars <= 1 ? 0xFFFF5555 : white, true);
		if (lost && (t / 300) % 2 == 0) {
			String ns = "NO SIGNAL";
			g.text(font, ns, cx - font.width(ns) / 2, cy - 30, 0xFFFF4444, true);
		}
	}

	private static final java.util.Random RNG = new java.util.Random();

	/** Аналогові перешкоди: «сніг», рядки-зриви, мерехтіння. strength 0..1. */
	private static void interference(GuiGraphicsExtractor g, int w, int h, float strength) {
		int specks = (int) (strength * strength * 900) + 40;
		for (int i = 0; i < specks; i++) {
			int x = RNG.nextInt(w), y = RNG.nextInt(h), s = 1 + RNG.nextInt(strength > 0.5f ? 3 : 2);
			int v = 140 + RNG.nextInt(116);
			int a = (int) (40 + strength * 150 * RNG.nextFloat());
			g.fill(x, y, x + s, y + 1, (a << 24) | (v << 16) | (v << 8) | v);
		}
		int tears = (int) (strength * 14) + (RNG.nextInt(30) == 0 ? 1 : 0);
		for (int i = 0; i < tears; i++) {
			int y = RNG.nextInt(h), th = 1 + RNG.nextInt(strength > 0.6f ? 6 : 2);
			int a = (int) (30 + strength * 120);
			g.fill(0, y, w, y + th, (a << 24) | (RNG.nextBoolean() ? 0xFFFFFF : 0x101010));
		}
		if (strength > 0.55f && RNG.nextFloat() < strength * 0.25f) {
			g.fill(0, 0, w, h, ((int) (strength * 110) << 24) | 0x9A9A9A); // кадр «згорів»
		}
		if (strength >= 1f) {
			for (int i = 0; i < 2500; i++) { // суцільний «сніг» — зв'язку немає
				int x = RNG.nextInt(w), y = RNG.nextInt(h), v = RNG.nextInt(256);
				g.fill(x, y, x + 2, y + 2, 0xE0000000 | (v << 16) | (v << 8) | v);
			}
		}
	}

	private static String heading(float yaw) {
		int deg = Math.floorMod(Math.round(yaw) + 180, 360); // 0 — північ
		String[] dirs = {"Пн", "ПнСх", "Сх", "ПдСх", "Пд", "ПдЗх", "Зх", "ПнЗх"};
		return deg + "° " + dirs[Math.floorMod(Math.round(deg / 45f), 8)];
	}
}
