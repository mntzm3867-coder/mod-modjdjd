package com.example.hdshdumnb.mixin;

import com.example.hdshdumnb.TweakEnderPearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class TweakEnderPearlStackMixin {
	@Shadow public abstract Item getItem();

	@Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
	private void tweakenderpearl$maxStack(CallbackInfoReturnable<Integer> cir) {
		if (TweakEnderPearl.MAX_STACK > 0 && this.getItem() == TweakEnderPearl.TARGET_ITEM) {
			cir.setReturnValue(TweakEnderPearl.MAX_STACK);
		}
	}
}
