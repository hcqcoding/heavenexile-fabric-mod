package com.heavenexile.mixin;

import com.heavenexile.enchantment.ZhanYaoSwordEnchantmentContext;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(EnchantmentHelper.class)
public abstract class ZhanYaoSwordEnchantmentHelperMixin {
	@Inject(method = "removeConflicts", at = @At("HEAD"), cancellable = true)
	private static void heavenexile$allowSwordEnchantmentsTogether(
			List<EnchantmentLevelEntry> possibleEnchantments,
			EnchantmentLevelEntry selectedEnchantment,
			CallbackInfo callbackInfo
	) {
		if (ZhanYaoSwordEnchantmentContext.allowsConflicts()) {
			callbackInfo.cancel();
		}
	}
}
