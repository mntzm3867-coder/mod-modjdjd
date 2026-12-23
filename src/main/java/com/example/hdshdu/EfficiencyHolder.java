package com.example.hdshdu;

import java.util.function.Function;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.enchantment.Enchantments;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class EfficiencyHolder implements ModInitializer {

	public static final String MOD_ID = "hdshdu";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) item — efficiency_holder
	// النمط: عنصر + التأثير: بدون + نمط التفعيل: عند الحمل

	public static class EFFICIENCY_HOLDEREnch extends Item {
		public EFFICIENCY_HOLDEREnch(Item.Properties properties) { super(properties); }
		@Override
		public ItemStack getDefaultInstance() {
			ItemStack stack = super.getDefaultInstance();
			stackEnchant(REGISTRY_LOOKUP, stack);
			return stack;
		}
	}


	public static final ResourceKey<Item> EFFICIENCY_HOLDER_ITEM_KEY =
			ResourceKey.create(Registries.ITEM, id("efficiency_holder"));
	public static final Item EFFICIENCY_HOLDER_ITEM = registerItem(EFFICIENCY_HOLDER_ITEM_KEY, EFFICIENCY_HOLDEREnch::new, new Item.Properties());
	// مخزن موفر السجلات — يُملأ عند إقلاع السيرفر لترجمة مفاتيح التعويذات المثبتة
	public static HolderLookup.Provider REGISTRY_LOOKUP = null;

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(output -> {
				ItemStack tabStack = new ItemStack(EFFICIENCY_HOLDER_ITEM);
				stackEnchant(output.getContext().holders(), tabStack);
				output.accept(tabStack);
				});
		// F13: مخزن السجلات للتعويضات المثبتة (يعمل على السيرفر المدمج أيضاً)
		ServerLifecycleEvents.SERVER_STARTED.register(server -> REGISTRY_LOOKUP = server.registryAccess());

		// التأثير عند حمل العنصر باليد
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				ItemStack held = player.getMainHandItem();
				ItemStack off = player.getOffhandItem();
				if (held.getItem() == EFFICIENCY_HOLDER_ITEM || off.getItem() == EFFICIENCY_HOLDER_ITEM) {

				}
			}
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void stackEnchant(HolderLookup.Provider lookup, ItemStack stack) {
		if (lookup == null) { return; }
		stack.enchant(lookup.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.EFFICIENCY), 10);
	}

	private static Item registerItem(ResourceKey<Item> key, Function<Item.Properties, Item> factory, Item.Properties properties) {
		Item item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}
}
