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

public class MyEnchantTool implements ModInitializer {

	public static final String MOD_ID = "hdshdu";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) أداة سلوك التعويذة my_enchant
	// النمط: أداة (سيف، درجة ماسي) — عند الضرب: تنفيذ الأمر /summon minecraft:tnt ~ ~ ~ (عند هدف الضرب) + التأثير: بدون

	public static class MY_ENCHANT_TOOLTool extends Item {
		public MY_ENCHANT_TOOLTool(Item.Properties properties) {
			super(properties);
		}
		@Override
		public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			if (!attacker.level().isClientSide()) {
				if (attacker instanceof ServerPlayer sp) {
					sp.level().getServer().getCommands().performPrefixedCommand(
							sp.createCommandSourceStack().withPermission(LevelBasedPermissionSet.GAMEMASTER).withSuppressedOutput().withPosition(target.position()), "summon minecraft:tnt ~ ~ ~");
				}

			}
			super.hurtEnemy(stack, target, attacker);
		}
	}

	public static final ResourceKey<Item> MY_ENCHANT_TOOL_ITEM_KEY =
			ResourceKey.create(Registries.ITEM, id("my_enchant_tool"));
	public static final Item MY_ENCHANT_TOOL_ITEM = registerItem(MY_ENCHANT_TOOL_ITEM_KEY, MY_ENCHANT_TOOLTool::new, new Item.Properties()
			.tool(ToolMaterial.DIAMOND, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 3, -2.4F, 0.0F));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(output -> output.accept(MY_ENCHANT_TOOL_ITEM));
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static Item registerItem(ResourceKey<Item> key, Function<Item.Properties, Item> factory, Item.Properties properties) {
		Item item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}
}
