package com.heavenexile.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.heavenexile.item.ShenxingfuItem;
import net.minecraft.entity.player.PlayerEntity;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
	@Inject(method = "jump", at = @At("TAIL"))
	private void heavenexile$boostRunningJump(CallbackInfo callbackInfo) {
		ShenxingfuItem.applyJumpBoost((PlayerEntity) (Object) this);
	}
}
