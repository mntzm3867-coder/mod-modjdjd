package com.example.hdshdumnb;


import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.entity.EntityType;

public class MyItem implements ModInitializer {

	public static final String MOD_ID = "hdshdumnb";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) speed
	// النمط: عنصر + التأثير: MOVEMENT_SPEED II + نمط التفعيل: عند الحمل

	public static final Item MY_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_item"),
			new Item(new Item.Properties()));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(entries -> entries.accept(MY_ITEM));
		// F12/F14: غنائم العالم — صناديق الكنوز وغنيمة البوس
		LootTableEvents.MODIFY.register((tableKey, tableBuilder, source) -> {
			if (tableKey.equals(BuiltInLootTables.BASTION_OTHER)
					|| tableKey.equals(BuiltInLootTables.BURIED_TREASURE)
					|| tableKey.equals(BuiltInLootTables.SHIPWRECK_TREASURE)
					|| tableKey.equals(BuiltInLootTables.SIMPLE_DUNGEON)) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1))
						.when(LootItemRandomChanceCondition.randomChance(0.30F))
						.add(LootItem.lootTableItem(MY_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)))));
			}
			if (tableKey.equals(EntityType.ENDER_DRAGON.getDefaultLootTable())) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1))
						.when(LootItemRandomChanceCondition.randomChance(1.00F))
						.add(LootItem.lootTableItem(MY_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)))));
			}
		});
		// تاجر قروي مخصص — صفقة جديدة لمهنة موجودة (تظهر ضمن صفقات المستوى عشوائياً مثل فانيليا)
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.FARMER, 1, factories ->
				factories.add((entity, random) -> new MerchantOffer(
						new ItemCost(Items.EMERALD, 1), new ItemStack(MY_ITEM, 1),
						12, 2, 0.05F)));
		ServerLifecycleEvents.SERVER_STARTED.register(server -> LOGGER.info("[ModForge] villager-trade registered: profession={} level={} trade={}", "farmer", 1, "buy minecraft:emerald x1 -> sell hdshdumnb:my_item x1"));
		// التأثير عند حمل العنصر باليد
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				ItemStack held = player.getMainHandItem();
				ItemStack off = player.getOffhandItem();
				if (held.getItem() == MY_ITEM || off.getItem() == MY_ITEM) {
					player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 1, false, true, true));
				}
			}
		});
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
