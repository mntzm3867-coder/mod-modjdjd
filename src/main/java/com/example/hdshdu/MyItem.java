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
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityTypes;

public class MyItem implements ModInitializer {

	public static final String MOD_ID = "hdshdu";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) speed
	// النمط: عنصر + التأثير: SPEED II + نمط التفعيل: عند الحمل

	public static final ResourceKey<Item> MY_ITEM_KEY =
			ResourceKey.create(Registries.ITEM, id("my_item"));
	public static final Item MY_ITEM = registerItem(MY_ITEM_KEY, Item::new, new Item.Properties());

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(output -> output.accept(MY_ITEM));
		// F12/F14: غنائم العالم — صناديق الكنوز وغنيمة البوس
		LootTableEvents.MODIFY.register((tableKey, tableBuilder, source, registries) -> {
			if (tableKey.equals(BuiltInLootTables.BASTION_OTHER)
					|| tableKey.equals(BuiltInLootTables.BURIED_TREASURE)
					|| tableKey.equals(BuiltInLootTables.SHIPWRECK_TREASURE)
					|| tableKey.equals(BuiltInLootTables.SIMPLE_DUNGEON)) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(Holder.direct(new ConstantValue(1)))
						.when(LootItemRandomChanceCondition.randomChance(0.30F))
						.add(LootItem.lootTableItem(MY_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(Holder.direct(new ConstantValue(1))))));
			}
			if (EntityTypes.ENDER_DRAGON.getDefaultLootTable().filter(tableKey::equals).isPresent()) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(Holder.direct(new ConstantValue(1)))
						.when(LootItemRandomChanceCondition.randomChance(1.00F))
						.add(LootItem.lootTableItem(MY_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(Holder.direct(new ConstantValue(1))))));
			}
		});
		// تاجر قروي مخصص — إدخال بيانات في السجل الديناميكي villager_trade + وسم دمج مع صفقات المهنة
		// الملفات: data/hdshdu/villager_trade/farmer/1/my_item.json و data/minecraft/tags/villager_trade/farmer/level_1.json
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			var trades = server.registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE);
			LOGGER.info("[ModForge] villager-trade loaded: {} present={} (registryCount={})", "hdshdu:farmer/1/my_item", trades.containsKey(Identifier.fromNamespaceAndPath("hdshdu", "farmer/1/my_item")), trades.keySet().size());
		});
		// التأثير عند حمل العنصر باليد
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				ItemStack held = player.getMainHandItem();
				ItemStack off = player.getOffhandItem();
				if (held.getItem() == MY_ITEM || off.getItem() == MY_ITEM) {
					player.addEffect(new MobEffectInstance(MobEffects.SPEED, 240, 1, false, true, true));
				}
			}
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static Item registerItem(ResourceKey<Item> key, Function<Item.Properties, Item> factory, Item.Properties properties) {
		Item item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}
}
