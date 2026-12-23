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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.tags.BlockTags;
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

public class MyTool implements ModInitializer {

	public static final String MOD_ID = "hdshdu";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) سيف · درجة ماسي · speed
	// النمط: أداة (سيف، درجة ماسي) — عند الضرب: تنفيذ الأمر /summon minecraft:lightning_bolt ~ ~ ~ (عند هدف الضرب) + التأثير: بدون

	public static class MY_TOOLTool extends Item {
		public MY_TOOLTool(Item.Properties properties) {
			super(properties);
		}
		@Override
		public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			if (!attacker.level().isClientSide()) {
				if (attacker instanceof ServerPlayer sp) {
					sp.level().getServer().getCommands().performPrefixedCommand(
							sp.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER).withSuppressedOutput().withPosition(target.position()), "summon minecraft:lightning_bolt ~ ~ ~");
				}

			}
			super.hurtEnemy(stack, target, attacker);
		}
	}

	public static final ResourceKey<Item> MY_TOOL_ITEM_KEY =
			ResourceKey.create(Registries.ITEM, id("my_tool"));
	public static final Item MY_TOOL_ITEM = registerItem(MY_TOOL_ITEM_KEY, MY_TOOLTool::new, new Item.Properties()
			.tool(ToolMaterial.DIAMOND, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 3, -2.4F, 0.0F));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(output -> output.accept(MY_TOOL_ITEM));
		// F12/F14: غنائم العالم — صناديق الكنوز وغنيمة البوس
		LootTableEvents.MODIFY.register((tableKey, tableBuilder, source, registries) -> {
			if (EntityTypes.ENDER_DRAGON.getDefaultLootTable().filter(tableKey::equals).isPresent()) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(Holder.direct(new ConstantValue(1)))
						.when(LootItemRandomChanceCondition.randomChance(1.00F))
						.add(LootItem.lootTableItem(MY_TOOL_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(Holder.direct(new ConstantValue(1))))));
			}
		});
		// تاجر قروي مخصص — إدخال بيانات في السجل الديناميكي villager_trade + وسم دمج مع صفقات المهنة
		// الملفات: data/hdshdu/villager_trade/farmer/1/my_tool.json و data/minecraft/tags/villager_trade/farmer/level_1.json
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			var trades = server.registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE);
			LOGGER.info("[ModForge] villager-trade loaded: {} present={} (registryCount={})", "hdshdu:farmer/1/my_tool", trades.containsKey(Identifier.fromNamespaceAndPath("hdshdu", "farmer/1/my_tool")), trades.keySet().size());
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
