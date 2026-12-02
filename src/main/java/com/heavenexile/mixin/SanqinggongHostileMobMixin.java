package com.heavenexile.mixin;

import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobEntity.class)
public abstract class SanqinggongHostileMobMixin {
	@Unique
	private static final RegistryKey<Structure> heavenexile$sanqinggongKey =
			RegistryKey.of(RegistryKeys.STRUCTURE, new Identifier("heavenexile", "sanqinggong"));

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void heavenexile$killHostileMobsInSanqinggong(CallbackInfo callbackInfo) {
		MobEntity mob = (MobEntity) (Object) this;
		if (!(mob instanceof HostileEntity) || !mob.isAlive() || !(mob.getWorld() instanceof ServerWorld world)) {
			return;
		}

		StructureAccessor structureAccessor = world.getStructureAccessor();
		StructureStart start = structureAccessor.getStructureContaining(
				mob.getBlockPos(),
				heavenexile$sanqinggongKey
		);
		if (start.hasChildren() && start.getBoundingBox().contains(mob.getBlockPos())) {
			mob.kill();
			callbackInfo.cancel();
		}
	}
}
