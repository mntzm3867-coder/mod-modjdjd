package com.example.hdshdu.mixin;

import com.example.hdshdu.TweakEnderPearl;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public abstract class TweakEnderPearlDurMixin {
	// getMaxDamage في 26.x على ItemStack بجسم getOrDefault(MAX_DAMAGE, 0) (javap) — تجاوز حقيقي يطبّق التعديل ويعيد الأصل
	public int getMaxDamage() {
		ItemStack stack = (ItemStack)(Object)this;
		if (TweakEnderPearl.MAX_DURABILITY > 0 && stack.getItem() == TweakEnderPearl.TARGET_ITEM) {
			return TweakEnderPearl.MAX_DURABILITY;
		}
		return stack.getOrDefault(DataComponents.MAX_DAMAGE, 0);
	}
}
