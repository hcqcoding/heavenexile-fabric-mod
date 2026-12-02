package com.heavenexile.mixin;

import com.heavenexile.enchantment.ZhanYaoSwordEnchantmentContext;
import com.heavenexile.item.ModItems;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.EnchantmentScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EnchantmentScreenHandler.class)
public abstract class ZhanYaoSwordEnchantingMixin {
	@Inject(
			method = "generateEnchantments(Lnet/minecraft/item/ItemStack;II)Ljava/util/List;",
			at = @At("HEAD")
	)
	private void heavenexile$beginSwordEnchanting(
			ItemStack stack,
			int slot,
			int level,
			CallbackInfoReturnable<List<EnchantmentLevelEntry>> callbackInfo
	) {
		ZhanYaoSwordEnchantmentContext.begin(stack.isOf(ModItems.ZHANYAOJIAN));
	}

	@Inject(
			method = "generateEnchantments(Lnet/minecraft/item/ItemStack;II)Ljava/util/List;",
			at = @At("RETURN")
	)
	private void heavenexile$endSwordEnchanting(
			ItemStack stack,
			int slot,
			int level,
			CallbackInfoReturnable<List<EnchantmentLevelEntry>> callbackInfo
	) {
		ZhanYaoSwordEnchantmentContext.end();
	}
}
