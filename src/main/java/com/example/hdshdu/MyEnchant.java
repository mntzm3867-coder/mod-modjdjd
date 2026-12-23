package com.example.hdshdu;


import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public class MyEnchant implements ModInitializer {

	public static final String MOD_ID = "hdshdu";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) تعويذة جديدة «my_enchant»
	// النمط: تعويذة (وزن 5، حد أقصى 3 مستويات) + التأثير: SPEED I

	@Override
	public void onInitialize() {
		// التعويذة معرفة كملف بيانات: data/hdshdu/enchantment/my_enchant.json (وزن 5، حد أقصى 3 مستويات)
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
