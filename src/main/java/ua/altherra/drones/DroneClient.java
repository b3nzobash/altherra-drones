package ua.altherra.drones;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;

import java.util.List;

/**
 * FPV-дрони сервера Altherra на клієнті: 3D-модель (assets/altherra/models/item/fpv_drone*.json),
 * предмети в меню креативу та плавна камера — поворот мишею одразу, без очікування сервера.
 * Сам дрон (політ, батарея, вибух) — на сервері Altherra (мод Altherra Server); без нього ці предмети нічого не роблять.
 */
final class DroneClient {
	private DroneClient() {
	}

	static void register() {
		ResourceKey<CreativeModeTab> tools = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("tools_and_utilities"));
		if (!oldClientHasDrones()) CreativeModeTabEvents.modifyOutputEvent(tools).register(out -> {
			out.accept(stack(false), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
			out.accept(stack(true), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		});
		// Голубина пошта (сервер — ua.altherra.server.Mail).
		CreativeModeTabEvents.modifyOutputEvent(tools).register(out -> {
			for (ItemStack st : mailItems()) out.accept(st, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		});
		// Ракетний комплекс «Іскандер»: частини, готова установка й ракета.
		ResourceKey<CreativeModeTab> combat = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("combat"));
		CreativeModeTabEvents.modifyOutputEvent(combat).register(out -> {
			for (ItemStack st : iskanderItems()) out.accept(st, CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
		});
	}

	/** Altherra Client 1.6.x мав дрони всередині (до появи цього мода) — щоб не було двох однакових предметів у меню. */
	private static boolean oldClientHasDrones() {
		return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("altherra-client")
				.map(m -> m.getMetadata().getVersion().getFriendlyString().startsWith("1.6."))
				.orElse(false);
	}

	/** Пошта й телеграф — ті самі предмети, що дає сервер (data/altherra/recipe/pigeon_egg, dovecote, cipher, telegraph*.json). */
	static List<ItemStack> mailItems() {
		return List.of(
				stackable(item("pigeon_egg", "Яйце голуба", ChatFormatting.WHITE, "minecraft:egg",
						List.of("Поклади в скриньку голубника — за 2 хв вилупиться голуб")), 16),
				stackable(item("pigeon", "Поштовий голуб", ChatFormatting.WHITE, "altherra:pigeon",
						List.of("ПКМ — написати й відправити лист чи посилку", "Летить над мапою — його можна підстрелити", "Важка посилка — летить повільніше")), 16),
				item("dovecote", "Голубник", ChatFormatting.GOLD, "minecraft:beehive",
						List.of("ПКМ по блоку — поставити. Сюди прилітають листи", "Сам виводить голубів: раз на 10 хв, до 4 у скриньці",
								"Перейменуй на ковадлі — і пиши на цю назву", "ПКМ — скринька, ЛКМ — забрати (лише власнику)")),
				item("cipher", "Чистий шифр", ChatFormatting.AQUA, "minecraft:tripwire_hook",
						List.of("ПКМ — отримати свій номер шифру", "Копія: ПКМ шифром, папір у лівій руці")),
				item("telegraph", "Телеграфний стіл", ChatFormatting.GOLD, "altherra:telegraph",
						List.of("Підведи до столу мідний ланцюг — це лінія", "ПКМ книжкою з текстом — телеграма на всі столи лінії",
								"ПКМ — скринька з телеграмами. Перейменуй на ковадлі — назва станції")),
				stackable(item("telegraph_tap", "Телеграфний відвід", ChatFormatting.DARK_AQUA, "altherra:telegraph_tap",
						List.of("ПКМ по мідному ланцюгу чужої лінії — підключитися", "Мовчки збирає копії всіх телеграм лінії", "ПКМ по відводу — прочитане, ЛКМ — зняти")), 4));
	}

	/** Ракетна техніка й ППО — ті самі предмети, що дають рецепти на сервері (data/altherra/recipe/iskander_*, neptune_*, ad_*.json). */
	static List<ItemStack> iskanderItems() {
		String part = "Частина пускової установки «Іскандер»";
		return List.of(
				item("iskander_chassis", "Шасі пускової установки", ChatFormatting.GOLD, "minecraft:minecart", List.of(part)),
				item("iskander_rail", "Пускова рама", ChatFormatting.GOLD, "minecraft:piston", List.of(part)),
				item("iskander_guidance", "Блок наведення", ChatFormatting.GOLD, "minecraft:recovery_compass", List.of(part)),
				item("iskander_launcher", "Пускова установка «Іскандер»", ChatFormatting.RED, "altherra:iskander_launcher",
						List.of("ПКМ по блоку — поставити", "ПКМ ракетою («Іскандер» чи «Нептун») — зарядити", "ПКМ — ввести ціль, ЛКМ — забрати")),
				item("iskander_missile", "Ракета «Іскандер»", ChatFormatting.RED, "altherra:iskander_missile",
						List.of("Заряджається в пускову установку", "Дальність 30–1500 блоків", "Збиває лише ППО 2-го рівня")),
				item("neptune_missile", "Крилата ракета «Нептун»", ChatFormatting.RED, "altherra:neptune_missile",
						List.of("Заряджається в пускову установку", "Летить низько над рельєфом і пікірує на ціль", "Дальність 30–2500 блоків", "Збивають обидва рівні ППО")),
				item("ad_gepard", "ППО «Гепард»", ChatFormatting.AQUA, "altherra:ad_gepard",
						List.of("Рівень 1: збиває крилаті ракети («Нептун»)", "Прикриває 110 блоків навколо", "ПКМ по блоку — поставити, ЛКМ — забрати")),
				item("ad_patriot", "ППО «Patriot»", ChatFormatting.AQUA, "altherra:ad_patriot",
						List.of("Рівень 2: збиває балістичні («Іскандер») і крилаті ракети", "Прикриває 220 блоків навколо",
								"Магазин: 4 ракети PAC-3 (ПКМ ракетою — зарядити)", "ПКМ по блоку — поставити, ЛКМ — забрати")),
				item("patriot_missile", "Ракета-перехоплювач PAC-3", ChatFormatting.AQUA, "altherra:patriot_missile",
						List.of("Боєкомплект для ППО «Patriot»", "ПКМ по комплексу — зарядити (до 4)")),
				aimable(item("javelin", "Javelin", ChatFormatting.GOLD, "altherra:javelin",
						List.of("Режим: самонаведення", "Затисни ПКМ — навести, ЛКМ — пуск (без повного захоплення — з розкидом)", "R — змінити режим (клавішу можна змінити в керуванні)",
								"Потрібні ракети Javelin, перезарядка 4 с", "Атака згори. Знищує установки, ППО й дрони"))),
				stackable(item("javelin_ammo", "Ракета Javelin", ChatFormatting.GOLD, "altherra:javelin_missile",
						List.of("Боєкомплект для Javelin", "Пускова бере її з інвентаря сама")), 4));
	}

	private static ItemStack stackable(ItemStack s, int max) {
		s.set(DataComponents.MAX_STACK_SIZE, max);
		return s;
	}

	/** Javelin піднімається до плеча, поки тримаєш ПКМ (як на сервері — Javelin.ensureAimable). */
	private static ItemStack aimable(ItemStack s) {
		s.set(DataComponents.CONSUMABLE, new net.minecraft.world.item.component.Consumable(3600f, net.minecraft.world.item.ItemUseAnimation.SPYGLASS,
				net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.wrapAsHolder(net.minecraft.sounds.SoundEvents.EMPTY), false, List.of()));
		s.set(DataComponents.USE_EFFECTS, new net.minecraft.world.item.component.UseEffects(false, true, 0.5f));
		return s;
	}

	private static ItemStack item(String kind, String name, ChatFormatting color, String model, List<String> lore) {
		ItemStack s = new ItemStack(Items.BREEZE_ROD);
		s.set(DataComponents.CUSTOM_NAME, Component.literal(name).withStyle(st -> st.withItalic(false).withColor(color)));
		s.set(DataComponents.LORE, new ItemLore(lore.stream().map(l -> line(l, ChatFormatting.GRAY)).toList()));
		s.set(DataComponents.MAX_STACK_SIZE, 1);
		CompoundTag tag = new CompoundTag();
		tag.putString("altherra", kind);
		s.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		s.set(DataComponents.ITEM_MODEL, Identifier.parse(model));
		return s;
	}

	/** Той самий предмет, що дає рецепт на сервері (data/altherra/recipe/fpv_drone*.json). */
	static ItemStack stack(boolean tnt) {
		ItemStack s = new ItemStack(Items.BREEZE_ROD);
		s.set(DataComponents.CUSTOM_NAME, Component.literal(tnt ? "FPV-дрон з ТНТ" : "FPV-дрон").withStyle(s1 -> s1.withItalic(false).withColor(tnt ? ChatFormatting.RED : ChatFormatting.AQUA)));
		s.set(DataComponents.LORE, new ItemLore(tnt
				? List.of(line("ПКМ по блоку — поставити, ПКМ по дрону — злетіти", ChatFormatting.GRAY),
						line("Shift — підірвати. Вибухає й від удару", ChatFormatting.GRAY),
						line("Над захищеним містом не руйнує блоків", ChatFormatting.DARK_GRAY))
				: List.of(line("ПКМ по блоку — поставити, ПКМ по дрону — злетіти", ChatFormatting.GRAY),
						line("ЛКМ по дрону — забрати. Shift у польоті — сісти", ChatFormatting.GRAY),
						line("Літає 90 с і до ~190 блоків від тебе", ChatFormatting.DARK_GRAY))));
		s.set(DataComponents.MAX_STACK_SIZE, 1);
		s.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		CompoundTag tag = new CompoundTag();
		tag.putString("altherra", tnt ? "drone_tnt" : "drone");
		s.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		s.set(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath("altherra", tnt ? "fpv_drone_tnt" : "fpv_drone"));
		return s;
	}

	private static Component line(String text, ChatFormatting color) {
		return Component.literal(text).withStyle(st -> st.withItalic(false).withColor(color));
	}

	/** Стан дрона, який сервер кладе в предмет моделі: idle, model, eye (або порожньо — старий сервер). */
	static String state(Entity e) {
		if (!isDrone(e)) return "";
		var data = ((Display.ItemDisplay) e).getItemStack().get(DataComponents.CUSTOM_DATA);
		if (data == null) return "";
		for (String st : new String[]{"idle", "model", "eye"}) {
			CompoundTag want = new CompoundTag();
			want.putString("altherra_drone_state", st);
			if (data.matchedBy(want)) return st;
		}
		return "";
	}

	/** Від чого грає звук моторів: від «ока» дрона в польоті (зі старим сервером — від будь-якої моделі не на землі). */
	static boolean isMotorSource(Entity e) {
		String st = state(e);
		return st.equals("eye") || (isDrone(e) && st.isEmpty());
	}

	/** Чи це дрон Altherra (сервер показує його як предметний дисплей з моделлю altherra:fpv_drone…). */
	static boolean isDrone(Entity e) {
		if (!(e instanceof Display.ItemDisplay d)) return false;
		Identifier model = d.getItemStack().get(DataComponents.ITEM_MODEL);
		return model != null && model.getNamespace().equals("altherra") && model.getPath().startsWith("fpv_drone");
	}
}
