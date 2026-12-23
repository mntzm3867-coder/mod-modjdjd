package com.example.hdshdu;

import java.util.function.Function;
import java.util.List;

import net.fabricmc.api.ModInitializer;

import net.minecraft.core.BlockPos;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.entity.EntitySpawnReason;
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

public class MyFood implements ModInitializer {

	public static final String MOD_ID = "hdshdu";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) speed · تغذية 4
	// النمط: طعام (تغذية 4، تشبع 1.0F، استدعاء عند الأكل: كريبر) + التأثير: SPEED II

	public static class MY_FOODFoodItem extends Item {
		public MY_FOODFoodItem(Item.Properties properties) { super(properties); }
		@Override
		public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
			if (!level.isClientSide() && user instanceof ServerPlayer sp) {
				spawnEntityAt((ServerLevel) level, "minecraft:creeper", user.blockPosition(), 1);
			}
			return stack.finishUsingItem(level, user);
		}
	}

	public static final ResourceKey<Item> MY_FOOD_ITEM_KEY =
			ResourceKey.create(Registries.ITEM, id("my_food"));
	public static final Item MY_FOOD_ITEM = registerItem(MY_FOOD_ITEM_KEY, MY_FOODFoodItem::new, new Item.Properties()
			.food(new FoodProperties.Builder()
					.nutrition(4)
					.saturationModifier(1.0F)
					.build(),
			Consumable.builder()
					.animation(ItemUseAnimation.EAT)
					.onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
							new MobEffectInstance(MobEffects.SPEED, 240, 1)
					)))
					.build()));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(output -> output.accept(MY_FOOD_ITEM));
		// F12/F14: غنائم العالم — صناديق الكنوز وغنيمة البوس
		LootTableEvents.MODIFY.register((tableKey, tableBuilder, source, registries) -> {
			if (EntityTypes.ENDER_DRAGON.getDefaultLootTable().filter(tableKey::equals).isPresent()) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(Holder.direct(new ConstantValue(1)))
						.when(LootItemRandomChanceCondition.randomChance(1.00F))
						.add(LootItem.lootTableItem(MY_FOOD_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(Holder.direct(new ConstantValue(1))))));
			}
		});
		// تاجر قروي مخصص — إدخال بيانات في السجل الديناميكي villager_trade + وسم دمج مع صفقات المهنة
		// الملفات: data/hdshdu/villager_trade/farmer/1/my_food.json و data/minecraft/tags/villager_trade/farmer/level_1.json
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			var trades = server.registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE);
			LOGGER.info("[ModForge] villager-trade loaded: {} present={} (registryCount={})", "hdshdu:farmer/1/my_food", trades.containsKey(Identifier.fromNamespaceAndPath("hdshdu", "farmer/1/my_food")), trades.keySet().size());
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void spawnEntityAt(ServerLevel level, String entityId, BlockPos pos, int count) {
		for (int i = 0; i < count; i++) {
			BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(entityId)).ifPresent(type -> {
				Entity e = type.create(level, EntitySpawnReason.COMMAND);
				if (e != null) {
					e.snapTo(pos, 0.0F, 0.0F);
					level.addFreshEntity(e);
				}
			});
		}
	}

	private static Item registerItem(ResourceKey<Item> key, Function<Item.Properties, Item> factory, Item.Properties properties) {
		Item item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}
}
