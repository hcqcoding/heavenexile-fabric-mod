package com.heavenexile.mixin;

import com.heavenexile.trade.ModTrades;
import net.minecraft.entity.passive.VillagerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerEntity.class)
public abstract class CartographerMapRefreshMixin {
	@Inject(method = "sendOffersToCustomer", at = @At("HEAD"))
	private void heavenexile$refreshMapBeforeSendingOffers(CallbackInfo callbackInfo) {
		ModTrades.refreshSanqinggongMap((VillagerEntity) (Object) this);
	}
}
