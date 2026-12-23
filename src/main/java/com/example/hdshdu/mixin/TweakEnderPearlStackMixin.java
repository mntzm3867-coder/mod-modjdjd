package com.example.hdshdu.mixin;

import com.example.hdshdu.TweakEnderPearl;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public abstract class TweakEnderPearlStackMixin {
	// getMaxStackSize في 26.x default على واجهة ItemInstance (javap) وMixin لا يستهدف
	// الواجهات — ندمج تجاوزاً حقيقياً في ItemStack يطبّق التعديل ويعيد سلوك الأصل لبقية العناصر
	public int getMaxStackSize() {
		ItemStack stack = (ItemStack)(Object)this;
		if (TweakEnderPearl.MAX_STACK > 0 && stack.getItem() == TweakEnderPearl.TARGET_ITEM) {
			return TweakEnderPearl.MAX_STACK;
		}
		return stack.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
	}
}
