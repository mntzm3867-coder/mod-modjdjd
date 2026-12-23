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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;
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

public class MyTool implements ModInitializer {

	public static final String MOD_ID = "hdshdumnb";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) سيف · درجة ماسي · speed
	// النمط: أداة (سيف، درجة ماسي) — عند الضرب: تنفيذ الأمر /summon minecraft:lightning_bolt ~ ~ ~ (عند هدف الضرب) + التأثير: بدون

	public static class MY_TOOLTool extends SwordItem {
		public MY_TOOLTool(Tier tier, Item.Properties properties) {
			super(tier, properties);
		}
		@Override
		public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			if (!attacker.level().isClientSide) {
				if (attacker instanceof ServerPlayer sp) {
					sp.getServer().getCommands().performPrefixedCommand(
							sp.createCommandSourceStack().withPermission(2).withSuppressedOutput().withPosition(target.position()), "summon minecraft:lightning_bolt ~ ~ ~");
				}

			}
			return super.hurtEnemy(stack, target, attacker);
		}
	}

	public static final Item MY_TOOL_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_tool"),
			new MY_TOOLTool(Tiers.DIAMOND, new Item.Properties()
					.attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3, -2.4F))));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(entries -> entries.accept(MY_TOOL_ITEM));
		// F12/F14: غنائم العالم — صناديق الكنوز وغنيمة البوس
		LootTableEvents.MODIFY.register((tableKey, tableBuilder, source) -> {
			if (tableKey.equals(EntityType.ENDER_DRAGON.getDefaultLootTable())) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1))
						.when(LootItemRandomChanceCondition.randomChance(1.00F))
						.add(LootItem.lootTableItem(MY_TOOL_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)))));
			}
		});
		// تاجر قروي مخصص — صفقة جديدة لمهنة موجودة (تظهر ضمن صفقات المستوى عشوائياً مثل فانيليا)
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.FARMER, 1, factories ->
				factories.add((entity, random) -> new MerchantOffer(
						new ItemCost(Items.EMERALD, 1), new ItemStack(MY_TOOL_ITEM, 1),
						12, 2, 0.05F)));
		ServerLifecycleEvents.SERVER_STARTED.register(server -> LOGGER.info("[ModForge] villager-trade registered: profession={} level={} trade={}", "farmer", 1, "buy minecraft:emerald x1 -> sell hdshdumnb:my_tool x1"));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
