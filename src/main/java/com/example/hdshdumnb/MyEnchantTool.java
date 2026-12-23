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

public class MyEnchantTool implements ModInitializer {

	public static final String MOD_ID = "hdshdumnb";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) أداة سلوك التعويذة my_enchant
	// النمط: أداة (سيف، درجة ماسي) — عند الضرب: تنفيذ الأمر /summon minecraft:tnt ~ ~ ~ (عند هدف الضرب) + التأثير: بدون

	public static class MY_ENCHANT_TOOLTool extends SwordItem {
		public MY_ENCHANT_TOOLTool(Tier tier, Item.Properties properties) {
			super(tier, properties);
		}
		@Override
		public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			if (!attacker.level().isClientSide) {
				if (attacker instanceof ServerPlayer sp) {
					sp.getServer().getCommands().performPrefixedCommand(
							sp.createCommandSourceStack().withPermission(2).withSuppressedOutput().withPosition(target.position()), "summon minecraft:tnt ~ ~ ~");
				}

			}
			return super.hurtEnemy(stack, target, attacker);
		}
	}

	public static final Item MY_ENCHANT_TOOL_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_enchant_tool"),
			new MY_ENCHANT_TOOLTool(Tiers.DIAMOND, new Item.Properties()
					.attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3, -2.4F))));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(entries -> entries.accept(MY_ENCHANT_TOOL_ITEM));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
