package com.example.hdshdumnb;


import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class MyEnchant implements ModInitializer {

	public static final String MOD_ID = "hdshdumnb";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) تعويذة جديدة «my_enchant»
	// النمط: تعويذة (وزن 5، حد أقصى 3 مستويات) + التأثير: MOVEMENT_SPEED I

	@Override
	public void onInitialize() {
		// التعويذة معرفة كملف بيانات: data/hdshdumnb/enchantment/my_enchant.json (وزن 5، حد أقصى 3 مستويات)
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
