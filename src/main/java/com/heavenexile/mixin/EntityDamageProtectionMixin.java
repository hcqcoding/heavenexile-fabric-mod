package com.heavenexile.mixin;

import com.heavenexile.item.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityDamageProtectionMixin {
	@Inject(method = "isInvulnerableTo", at = @At("RETURN"), cancellable = true)
	private void heavenexile$protectSwordBearer(
			DamageSource source,
			CallbackInfoReturnable<Boolean> callbackInfo
	) {
		if (callbackInfo.getReturnValue() || !((Object) this instanceof PlayerEntity player)) {
			return;
		}

		boolean holdingSword = player.getMainHandStack().isOf(ModItems.ZHANYAOJIAN)
				|| player.getOffHandStack().isOf(ModItems.ZHANYAOJIAN);
		if (holdingSword && (
				source.isIn(DamageTypeTags.IS_FIRE)
						|| source.isIn(DamageTypeTags.IS_LIGHTNING)
		)) {
			callbackInfo.setReturnValue(true);
		}
	}
}
