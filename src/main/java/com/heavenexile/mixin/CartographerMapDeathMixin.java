package com.heavenexile.mixin;

import com.heavenexile.trade.ModTrades;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.VillagerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class CartographerMapDeathMixin {
	@Inject(method = "onDeath", at = @At("HEAD"))
	private void heavenexile$releaseMapAssignment(DamageSource damageSource, CallbackInfo callbackInfo) {
		LivingEntity entity = (LivingEntity) (Object) this;
		if (entity instanceof VillagerEntity) {
			ModTrades.releaseCartographerMap(entity);
		}
	}
}
