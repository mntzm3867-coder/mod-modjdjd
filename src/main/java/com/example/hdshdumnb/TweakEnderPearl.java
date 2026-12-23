package com.example.hdshdumnb;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TweakEnderPearl implements ModInitializer {

	public static final String MOD_ID = "hdshdumnb";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// العنصر الأصلي المستهدف — تعديل عنصر موجود (لا عنصر جديد)
	public static final Item TARGET_ITEM = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("minecraft", "ender_pearl"));
	// 0 = بدون تغيير
	public static final int MAX_STACK = 64;
	public static final int USE_DURATION_TICKS = 0;
	// [v6] متانة مخصصة للعنصر المستهدف (0 = دون تغيير) — تعمل على الدرع وأي عنصر
	public static final int MAX_DURABILITY = 5088;
	public static final String[] LORE_LINES = {};

	@Override
	public void onInitialize() {
		LOGGER.info("[ModForge] item-mod ready: target=minecraft:ender_pearl stack={} useDurationTicks={} loreLines={} maxDurability={}", MAX_STACK, USE_DURATION_TICKS, LORE_LINES.length, MAX_DURABILITY);
	}
}
