package com.example.hdshdumnb;


import net.fabricmc.api.ModInitializer;

import net.minecraft.core.BlockPos;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodProperties;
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

public class MyFood implements ModInitializer {

	public static final String MOD_ID = "hdshdumnb";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) speed · تغذية 4
	// النمط: طعام (تغذية 4، تشبع 1.0F، استدعاء عند الأكل: كريبر) + التأثير: MOVEMENT_SPEED II

	public static class MY_FOODFoodItem extends Item {
		public MY_FOODFoodItem(Item.Properties properties) { super(properties); }
		@Override
		public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
			if (!level.isClientSide && user instanceof ServerPlayer sp) {
				spawnEntityAt((ServerLevel) level, "minecraft:creeper", user.blockPosition(), 1);
			}
			return user.eat(level, stack);
		}
	}

	public static final Item MY_FOOD_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_food"),
			new MY_FOODFoodItem(new Item.Properties().food(new FoodProperties.Builder()
					.nutrition(4)
					.saturationModifier(1.0F)
					.effect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 1), 1.0F)
					.build())));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(entries -> entries.accept(MY_FOOD_ITEM));
		// F12/F14: غنائم العالم — صناديق الكنوز وغنيمة البوس
		LootTableEvents.MODIFY.register((tableKey, tableBuilder, source) -> {
			if (tableKey.equals(EntityType.ENDER_DRAGON.getDefaultLootTable())) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1))
						.when(LootItemRandomChanceCondition.randomChance(1.00F))
						.add(LootItem.lootTableItem(MY_FOOD_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)))));
			}
		});
		// تاجر قروي مخصص — صفقة جديدة لمهنة موجودة (تظهر ضمن صفقات المستوى عشوائياً مثل فانيليا)
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.FARMER, 1, factories ->
				factories.add((entity, random) -> new MerchantOffer(
						new ItemCost(Items.EMERALD, 1), new ItemStack(MY_FOOD_ITEM, 1),
						12, 2, 0.05F)));
		ServerLifecycleEvents.SERVER_STARTED.register(server -> LOGGER.info("[ModForge] villager-trade registered: profession={} level={} trade={}", "farmer", 1, "buy minecraft:emerald x1 -> sell hdshdumnb:my_food x1"));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void spawnEntityAt(ServerLevel level, String entityId, BlockPos pos, int count) {
		for (int i = 0; i < count; i++) {
			EntityType.byString(entityId).ifPresent(type -> {
				Entity e = type.create(level);
				if (e != null) {
					e.moveTo(pos, 0.0F, 0.0F);
					level.addFreshEntity(e);
				}
			});
		}
	}
}
