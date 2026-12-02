package com.heavenexile.mixin;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureStart;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.Box;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerWorld.class)
public abstract class SanqinggongSpawnMixin {
	@Unique
	private static final RegistryKey<Structure> heavenexile$sanqinggongKey =
			RegistryKey.of(RegistryKeys.STRUCTURE, new Identifier("heavenexile", "sanqinggong"));

	@Inject(method = "spawnEntity", at = @At("HEAD"), cancellable = true)
	private void heavenexile$limitSanqinggongSpawns(Entity entity, CallbackInfoReturnable<Boolean> callbackInfo) {
		if (!(entity instanceof MobEntity)) {
			return;
		}

		ServerWorld world = (ServerWorld) (Object) this;
		StructureAccessor structureAccessor = world.getStructureAccessor();
		StructureStart start = structureAccessor.getStructureContaining(entity.getBlockPos(), heavenexile$sanqinggongKey);
		if (!start.hasChildren()) {
			return;
		}
		if (!(entity instanceof CatEntity)) {
			callbackInfo.setReturnValue(false);
			return;
		}

		BlockBox bounds = start.getBoundingBox();
		Box region = new Box(
				bounds.getMinX(), bounds.getMinY(), bounds.getMinZ(),
				bounds.getMaxX() + 1.0, bounds.getMaxY() + 1.0, bounds.getMaxZ() + 1.0
		);
		long cats = world.getEntitiesByClass(CatEntity.class, region, CatEntity::isAlive).size();
		if (cats >= 15) {
			callbackInfo.setReturnValue(false);
		}
	}
}
