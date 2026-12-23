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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityTypes;

public class MyBlock implements ModInitializer {

	public static final String MOD_ID = "hdshdu";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) speed · ترسبن أيتم: minecraft:apple ×1
	// النمط: بلوك (سلوك المشي فوقه: ترسبن أيتم minecraft:apple ×1 على الأرض كل 3 ثانية) + التأثير: SPEED II + نمط التفعيل: عند الحمل

	public static final ResourceKey<Block> MY_BLOCK_KEY =
			ResourceKey.create(Registries.BLOCK, id("my_block"));
	public static final ResourceKey<Item> MY_ITEM_KEY =
			ResourceKey.create(Registries.ITEM, id("my_block"));
	public static final Block MY_BLOCK = registerBlockWithItem(MY_BLOCK_KEY, MY_ITEM_KEY, Block::new,
			BlockBehaviour.Properties.of().strength(1.5F, 6.0F).sound(BlockSoundSets.STONE));

	private static final java.util.Map<java.util.UUID, Long> MF_ITEM_CD = new java.util.HashMap<>();

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// تبويب إبداع مخصص — كل عناصر المود تُعرض هنا بدل تبويبات اللعبة الافتراضية
	public static final CreativeModeTab CUSTOM_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
			id("main"),
			FabricCreativeModeTab.builder()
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
		LootTableEvents.MODIFY.register((tableKey, tableBuilder, source, registries) -> {
			if (EntityTypes.ENDER_DRAGON.getDefaultLootTable().filter(tableKey::equals).isPresent()) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(Holder.direct(new ConstantValue(1)))
						.when(LootItemRandomChanceCondition.randomChance(1.00F))
						.add(LootItem.lootTableItem(MY_BLOCK.asItem()).setWeight(1)
								.apply(SetItemCountFunction.setCount(Holder.direct(new ConstantValue(1))))));
			}
		});
		// تاجر قروي مخصص — إدخال بيانات في السجل الديناميكي villager_trade + وسم دمج مع صفقات المهنة
		// الملفات: data/hdshdu/villager_trade/farmer/1/my_block.json و data/minecraft/tags/villager_trade/farmer/level_1.json
		ServerLifecycleEvents.SERVER_STARTED.register(server -> {
			var trades = server.registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE);
			LOGGER.info("[ModForge] villager-trade loaded: {} present={} (registryCount={})", "hdshdu:farmer/1/my_block", trades.containsKey(Identifier.fromNamespaceAndPath("hdshdu", "farmer/1/my_block")), trades.keySet().size());
		});
		// التأثير عند حمل البلوك باليد
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				ItemStack held = player.getMainHandItem();
				ItemStack off = player.getOffhandItem();
				if (held.getItem() == MY_BLOCK.asItem() || off.getItem() == MY_BLOCK.asItem()) {
					player.addEffect(new MobEffectInstance(MobEffects.SPEED, 240, 1, false, true, true));
				}
			}
		});
		// سلوك البلوك عند المشي/الوقوف فوقه
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				if (player.level().getBlockState(player.blockPosition().below()).getBlock() == MY_BLOCK) {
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

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void giveItemTo(ServerPlayer player, String itemId, int count, boolean drop) {
		BuiltInRegistries.ITEM.getOptional(Identifier.parse(itemId)).ifPresent(item -> {
			ItemStack st = new ItemStack(item, Math.max(1, count));
			if (drop) {
				player.drop(st, false);
			} else if (!player.getInventory().add(st)) {
				player.drop(st, false);
			}
		});
	}
	private static Block registerBlockWithItem(ResourceKey<Block> blockKey, ResourceKey<Item> itemKey,
			Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		Block block = registerBlock(blockKey, factory, properties);
		BlockItem blockItem = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
		Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
		return block;
	}

	private static Block registerBlock(ResourceKey<Block> key, Function<BlockBehaviour.Properties, Block> factory,
			BlockBehaviour.Properties properties) {
		Block block = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.BLOCK, key, block);
	}
}
