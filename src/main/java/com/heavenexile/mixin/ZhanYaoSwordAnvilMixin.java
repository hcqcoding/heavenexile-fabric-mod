package com.heavenexile.mixin;

import com.heavenexile.item.ModItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AnvilScreenHandler.class)
public abstract class ZhanYaoSwordAnvilMixin {
	@Redirect(
			method = "updateResult",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/enchantment/Enchantment;canCombine(Lnet/minecraft/enchantment/Enchantment;)Z"
			)
	)
	private boolean heavenexile$allowSwordEnchantmentsTogether(
			Enchantment enchantment,
			Enchantment other
	) {
		AnvilScreenHandler handler = (AnvilScreenHandler) (Object) this;
		ItemStack target = handler.getSlot(AnvilScreenHandler.INPUT_1_ID).getStack();
		return target.isOf(ModItems.ZHANYAOJIAN) || enchantment.canCombine(other);
	}

	@Redirect(
			method = "updateResult",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/screen/Property;set(I)V"
			)
	)
	private void heavenexile$capSwordAnvilCost(Property property, int cost) {
		AnvilScreenHandler handler = (AnvilScreenHandler) (Object) this;
		ItemStack target = handler.getSlot(AnvilScreenHandler.INPUT_1_ID).getStack();
		property.set(target.isOf(ModItems.ZHANYAOJIAN) ? Math.min(cost, 39) : cost);
	}
}
