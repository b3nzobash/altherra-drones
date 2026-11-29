package ua.altherra.drones;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Приціл Javelin: поки тримаєш ПКМ у режимі самонаведення — зелена картинка тепловізора, рамка захоплення з хрестиком
 * (блимає, поки триває захоплення, і горить суцільно, коли ціль захоплено — тоді ЛКМ, пуск) і наближення (див. AbstractClientPlayerMixin).
 * Стан захоплення приходить із сервера (JavelinNet); зі старим сервером — оцінка за часом утримання ПКМ.
 */
public final class JavelinFx {
	/** Скільки тіків триває захоплення на сервері (Javelin.LOCK_TICKS). */
	private static final int LOCK_TICKS = 30;
	/** Зона фокусу в градусах (Javelin.FOCUS_CONE на сервері). */
	private static final double FOCUS_CONE = 7.0;
	private static double boxX, boxY;

	private JavelinFx() {
	}

	static void register() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.MISC_OVERLAYS, Identifier.fromNamespaceAndPath("altherra", "javelin_sight"), JavelinFx::sight);
		hideFirstPersonModel();
	}

	/**
	 * Мод First-person Model малює від першої особи власне тіло з предметом у руці — у прицілі піднята труба закриває
	 * пів екрана. У нього є API «не вмикатися зараз» (ActivationHandler): реєструємо обробник через рефлексію,
	 * щоб наш мод від нього не залежав і без нього працював як звичайно.
	 */
	private static void hideFirstPersonModel() {
		if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("firstperson")) return;
		try {
			Class<?> handler = Class.forName("dev.tr7zw.firstperson.api.ActivationHandler");
			Object proxy = java.lang.reflect.Proxy.newProxyInstance(JavelinFx.class.getClassLoader(), new Class<?>[]{handler}, (obj, method, args) -> {
				switch (method.getName()) {
					case "preventFirstperson":
						Minecraft mc = Minecraft.getInstance();
						return mc.player != null && aiming(mc.player);
					case "hashCode":
						return System.identityHashCode(obj);
					case "equals":
						return obj == args[0];
					case "toString":
						return "AltherraJavelinSight";
					default:
						return null;
				}
			});
			Class.forName("dev.tr7zw.firstperson.api.FirstPersonAPI").getMethod("registerPlayerHandler", Object.class).invoke(null, proxy);
		} catch (ReflectiveOperationException | LinkageError e) {
			org.slf4j.LoggerFactory.getLogger("altherra-drones").warn("First-person Model: не вдалося підключитися ({})", e.toString());
		}
	}

	static boolean isJavelin(ItemStack s) {
		CustomData data = s.get(DataComponents.CUSTOM_DATA);
		if (data == null) return false;
		CompoundTag want = new CompoundTag();
		want.putString("altherra", "javelin");
		return data.matchedBy(want);
	}

	private static boolean coordsMode(ItemStack s) {
		CustomData data = s.get(DataComponents.CUSTOM_DATA);
		if (data == null) return false;
		CompoundTag want = new CompoundTag();
		want.putString("javelin_mode", "coords");
		return data.matchedBy(want);
	}

	/** Цілимося з Javelin у режимі самонаведення (затиснуто ПКМ). */
	public static boolean aiming(Player p) {
		return p != null && p.isUsingItem() && isJavelin(p.getUseItem()) && !coordsMode(p.getUseItem());
	}

	private static void sight(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		if (!aiming(mc.player) || !mc.options.getCameraType().isFirstPerson()) return;
		int w = g.guiWidth(), h = g.guiHeight();
		int cx = w / 2, cy = h / 2;
		int t = mc.player.getTicksUsingItem();
		double k;
		boolean locked;
		boolean searching = false;
		if (JavelinNet.serverSupported()) {
			locked = JavelinNet.state == 2;
			searching = JavelinNet.state == 0;
			k = locked ? 1 : JavelinNet.progress;
		} else {
			locked = t >= LOCK_TICKS;
			k = Math.min(1, t / (double) LOCK_TICKS);
		}
		int green = 0xFF3CFF5A;
		int dim = 0x993CFF5A;

		// Тепловізор: зелений відтінок, затемнення країв, рядки розгортки.
		g.fill(0, 0, w, h, 0x2A0F5A1E);
		int edge = Math.min(w, h) / 6;
		for (int i = 0; i < edge; i += 2) {
			int a = (int) (0x90 * (1 - i / (double) edge)) << 24;
			g.fill(0, i, w, i + 2, a);
			g.fill(0, h - i - 2, w, h - i, a);
			g.fill(i, 0, i + 2, h, a);
			g.fill(w - i - 2, 0, w - i, h, a);
		}
		for (int y = 0; y < h; y += 3) g.fill(0, y, w, y + 1, 0x12000000);

		// Хрестик посередині: тонкі лінії через увесь екран із розривом у центрі.
		int gap = 26;
		g.fill(edge, cy, cx - gap, cy + 1, dim);
		g.fill(cx + gap, cy, w - edge, cy + 1, dim);
		g.fill(cx, edge, cx + 1, cy - gap, dim);
		g.fill(cx, cy + gap, cx + 1, h - edge, dim);
		g.fill(cx - 1, cy - 1, cx + 2, cy + 2, green);

		// Зона фокусу: поки ціль у ній, рамка сама її веде (той самий кут, що на сервері — Javelin.FOCUS_CONE).
		var cam = mc.gameRenderer.mainCamera();
		double scale = (h / 2.0) / Math.tan(Math.toRadians(cam.getFov()) / 2);
		int zone = (int) Math.max(40, Math.min(Math.min(w, h) / 2.0 - edge, Math.tan(Math.toRadians(FOCUS_CONE)) * scale));

		// Рамка захоплення: стискається під час захоплення, блимає; захоплено — суцільна й товстіша. Стоїть на цілі.
		double fx = cx, fy = cy;
		if (JavelinNet.hasTarget && !searching) {
			var pos = cam.position();
			double dx = JavelinNet.tx - pos.x, dy = JavelinNet.ty - pos.y, dz = JavelinNet.tz - pos.z;
			var f = cam.forwardVector();
			var u = cam.upVector();
			var l = cam.leftVector();
			double zc = dx * f.x() + dy * f.y() + dz * f.z();
			if (zc > 0.1) {
				double xc = -(dx * l.x() + dy * l.y() + dz * l.z());
				double yc = dx * u.x() + dy * u.y() + dz * u.z();
				fx = cx + Math.max(-zone, Math.min(zone, xc / zc * scale));
				fy = cy - Math.max(-zone, Math.min(zone, yc / zc * scale));
			}
		}
		// Плавно: позиція з сервера приходить 20 разів на секунду, а кадрів більше.
		boxX += (fx - boxX) * 0.35;
		boxY += (fy - boxY) * 0.35;
		if (searching) {
			boxX = cx;
			boxY = cy;
		}
		int bxC = (int) Math.round(boxX), byC = (int) Math.round(boxY);
		int half = (int) (34 - 14 * k);
		boolean show = !searching && (locked || (t / 3) % 2 == 0);
		if (show) {
			int th = locked ? 2 : 1;
			frame(g, bxC - half, byC - half * 3 / 4, bxC + half, byC + half * 3 / 4, th, green);
			if (bxC != cx || byC != cy) g.fill(bxC - 1, byC - 1, bxC + 2, byC + 2, green); // точка цілі
		}
		// Кутові дужки — межа зони фокусу.
		int bx = zone, by = zone, len = 10;
		corner(g, cx - bx, cy - by, len, 1, 1, dim);
		corner(g, cx + bx, cy - by, len, -1, 1, dim);
		corner(g, cx - bx, cy + by, len, 1, -1, dim);
		corner(g, cx + bx, cy + by, len, -1, -1, dim);

		var font = mc.font;
		String top = "JAVELIN  ·  TOP ATTACK";
		g.text(font, top, cx - font.width(top) / 2, cy - by - 14, green, false);
		boolean reload = mc.player.getCooldowns().isOnCooldown(mc.player.getUseItem());
		String status = reload ? "ПЕРЕЗАРЯДКА" : searching ? "НАВЕДИ НА ЦІЛЬ" : locked ? "ЦІЛЬ ЗАХОПЛЕНО — ЛКМ, ПУСК" : "ЗАХОПЛЕННЯ " + (int) (k * 100) + "%";
		g.text(font, status, cx - font.width(status) / 2, cy + by + 6, locked ? 0xFFFFFFFF : green, false);
		if (!locked && !reload) {
			String hint = "ЛКМ — пуск з розкидом";
			g.text(font, hint, cx - font.width(hint) / 2, cy + by + 18, dim, false);
		}
	}

	private static void frame(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int th, int color) {
		g.fill(x0, y0, x1, y0 + th, color);
		g.fill(x0, y1 - th, x1, y1, color);
		g.fill(x0, y0, x0 + th, y1, color);
		g.fill(x1 - th, y0, x1, y1, color);
	}

	private static void corner(GuiGraphicsExtractor g, int x, int y, int len, int dx, int dy, int color) {
		g.fill(Math.min(x, x + dx * len), y, Math.max(x, x + dx * len), y + 1, color);
		g.fill(x, Math.min(y, y + dy * len), x + 1, Math.max(y, y + dy * len), color);
	}
}
