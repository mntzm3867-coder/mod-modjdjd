package com.example.hdshdumnb;


import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.entity.EntityType;

public class MyBlock implements ModInitializer {

	public static final String MOD_ID = "hdshdumnb";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) speed · ترسبن أيتم: minecraft:apple ×1
	// النمط: بلوك (سلوك المشي فوقه: ترسبن أيتم minecraft:apple ×1 على الأرض كل 3 ثانية) + التأثير: MOVEMENT_SPEED II + نمط التفعيل: عند الحمل

	public static final Block MY_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
			id("my_block"),
			new Block(BlockBehaviour.Properties.of().strength(1.5F, 6.0F).sound(SoundType.STONE)));
	public static final BlockItem MY_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_block"),
			new BlockItem(MY_BLOCK, new Item.Properties()));

	private static final java.util.Map<java.util.UUID, Long> MF_ITEM_CD = new java.util.HashMap<>();

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// تبويب إبداع مخصص — كل عناصر المود تُعرض هنا بدل تبويبات اللعبة الافتراضية
	public static final CreativeModeTab CUSTOM_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
			id("main"),
			FabricItemGroup.builder()
					.title(Component.translatable("itemGroup." + MOD_ID + ".main"))
					.icon(() -> new ItemStack(MY_BLOCK))
					.displayItems((parameters, output) -> {
						output.accept(MY_BLOCK);
					})
					.build());

	@Override
	public void onInitialize() {
		// تحقق بيانات التسجيل — المفتاح في سجل التبويبات الرسمي + عدد التبويبات
		LOGGER.info("[ModForge] custom creative tab registered: {} order={} — registryKey={} allTabs={} serverTabs={}", MOD_ID + ":main", "auto", BuiltInRegistries.CREATIVE_MODE_TAB.getKey(CUSTOM_TAB), CreativeModeTabs.allTabs().size(), CreativeModeTabs.tabs().size());
		// F11: توليد البلوك في أبعاد العالم المختارة (عروق خام)
		BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(),
				GenerationStep.Decoration.UNDERGROUND_ORES,
				ResourceKey.create(Registries.PLACED_FEATURE, id("my_block_ow")));
		BiomeModifications.addFeature(BiomeSelectors.foundInTheEnd(),
				GenerationStep.Decoration.UNDERGROUND_ORES,
				ResourceKey.create(Registries.PLACED_FEATURE, id("my_block_end")));
		// F12/F14: غنائم العالم — صناديق الكنوز وغنيمة البوس
		LootTableEvents.MODIFY.register((tableKey, tableBuilder, source) -> {
			if (tableKey.equals(EntityType.ENDER_DRAGON.getDefaultLootTable())) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1))
						.when(LootItemRandomChanceCondition.randomChance(1.00F))
						.add(LootItem.lootTableItem(MY_BLOCK_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)))));
			}
		});
		// تاجر قروي مخصص — صفقة جديدة لمهنة موجودة (تظهر ضمن صفقات المستوى عشوائياً مثل فانيليا)
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.FARMER, 1, factories ->
				factories.add((entity, random) -> new MerchantOffer(
						new ItemCost(Items.EMERALD, 1), new ItemStack(MY_BLOCK_ITEM, 1),
						12, 2, 0.05F)));
		ServerLifecycleEvents.SERVER_STARTED.register(server -> LOGGER.info("[ModForge] villager-trade registered: profession={} level={} trade={}", "farmer", 1, "buy minecraft:emerald x1 -> sell hdshdumnb:my_block x1"));
		// التأثير عند حمل البلوك باليد
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				ItemStack held = player.getMainHandItem();
				ItemStack off = player.getOffhandItem();
				if (held.getItem() == MY_BLOCK.asItem() || off.getItem() == MY_BLOCK.asItem()) {
					player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 1, false, true, true));
				}
			}
		});
		// سلوك البلوك عند المشي/الوقوف فوقه
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				if (player.level().getBlockState(player.blockPosition().below()).is(MY_BLOCK)) {
					if (MF_ITEM_CD.size() > 512) {
						MF_ITEM_CD.clear();
					}
					if (server.getTickCount() >= MF_ITEM_CD.getOrDefault(player.getUUID(), 0L)) {
						MF_ITEM_CD.put(player.getUUID(), server.getTickCount() + 60L);
						giveItemTo(player, "minecraft:apple", 1, true);
					}
				}
			}
		});
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void giveItemTo(ServerPlayer player, String itemId, int count, boolean drop) {
		ResourceLocation giveRid = ResourceLocation.tryParse(itemId);
		if (giveRid == null) {
			return;
		}
		BuiltInRegistries.ITEM.getOptional(giveRid).ifPresent(item -> {
			ItemStack st = new ItemStack(item, Math.max(1, count));
			if (drop) {
				player.drop(st, false);
			} else if (!player.getInventory().add(st)) {
				player.drop(st, false);
			}
		});
	}
}
