package com.heavenexile.mixin;

import com.heavenexile.trade.ModTrades;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.VillagerProfession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerEntity.class)
public abstract class CartographerNoviceMapMixin {
	@Inject(method = "fillRecipes", at = @At("TAIL"))
	private void heavenexile$addNoviceSanqinggongMap(CallbackInfo callbackInfo) {
		VillagerEntity villager = (VillagerEntity) (Object) this;
		if (villager.getVillagerData().getProfession() != VillagerProfession.CARTOGRAPHER
				|| villager.getVillagerData().getLevel() != 1) {
			return;
		}

		TradeOfferList offers = villager.getOffers();
		for (TradeOffer offer : offers) {
			if (ModTrades.isSanqinggongMap(offer)) {
				return;
			}
		}

		TradeOffer mapOffer = ModTrades.createSanqinggongMap(villager, villager.getRandom());
		if (mapOffer != null) {
			offers.add(mapOffer);
		}
	}
}
