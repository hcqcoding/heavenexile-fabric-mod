package com.heavenexile.item;

import com.heavenexile.HeavenexileMod;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class WuleifuItem extends Item {
	private static final float BASE_TOTAL_DAMAGE = 250.0F;
	private static final int TOTAL_STRIKES = 5;
	private static final List<LightningSequence> PENDING_STRIKES = new ArrayList<>();
	private static final RegistryKey<DamageType> DAMAGE_TYPE = RegistryKey.of(
			RegistryKeys.DAMAGE_TYPE,
			HeavenexileMod.id("wuleifu")
	);
	private final float damageMultiplier;

	public WuleifuItem(Settings properties) {
		this(properties, 1.0F);
	}

	public WuleifuItem(Settings properties, float damageMultiplier) {
		super(properties);
		this.damageMultiplier = damageMultiplier;
	}

	public static ActionResult useOnEntity(
			ItemStack stack,
			PlayerEntity user,
			Entity target,
			World level
	) {
		if (!(target instanceof LivingEntity livingTarget)) {
			return ActionResult.PASS;
		}

		if (level.isClient) {
			return ActionResult.SUCCESS;
		}

		if (!(level instanceof ServerWorld serverLevel)) {
			return ActionResult.PASS;
		}

		Vec3d direction = new Vec3d(livingTarget.getX() - user.getX(), 0, livingTarget.getZ() - user.getZ());
		if (direction.lengthSquared() < 1.0E-6) {
			direction = user.getRotationVec(1.0F).multiply(1, 0, 1);
		}
		if (direction.lengthSquared() < 1.0E-6) {
			direction = new Vec3d(0, 0, 1);
		}
		direction = direction.normalize();

		double knockbackDistance = 0;
		for (double distance = 0.5; distance <= 7.0; distance += 0.5) {
			Box destination = livingTarget.getBoundingBox().offset(
					direction.x * distance,
					0,
					direction.z * distance
			);
			if (!serverLevel.isSpaceEmpty(livingTarget, destination)) {
				break;
			}
			knockbackDistance = distance;
		}
		if (knockbackDistance > 0) {
			target.setPosition(
					livingTarget.getX() + direction.x * knockbackDistance,
					livingTarget.getY(),
					livingTarget.getZ() + direction.z * knockbackDistance
			);
			livingTarget.setVelocity(direction.x * 0.35, 0.35, direction.z * 0.35);
		}

		ServerPlayerEntity cause = user instanceof ServerPlayerEntity serverPlayer ? serverPlayer : null;
		float damage = BASE_TOTAL_DAMAGE / TOTAL_STRIKES *
				((WuleifuItem) stack.getItem()).damageMultiplier;
		strike(serverLevel, livingTarget, cause, damage);
		PENDING_STRIKES.add(new LightningSequence(
				serverLevel,
				livingTarget,
				cause,
				damage,
				TOTAL_STRIKES - 1
		));

		if (!user.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		return ActionResult.SUCCESS;
	}

	public static void tick() {
		Iterator<LightningSequence> iterator = PENDING_STRIKES.iterator();
		while (iterator.hasNext()) {
			LightningSequence sequence = iterator.next();
			if (!sequence.target.isAlive() || sequence.target.getWorld() != sequence.level) {
				iterator.remove();
				continue;
			}

			sequence.ticksUntilStrike--;
			if (sequence.ticksUntilStrike <= 0) {
				strike(sequence.level, sequence.target, sequence.cause, sequence.damage);
				sequence.strikesRemaining--;
				sequence.ticksUntilStrike = 4;
				if (sequence.strikesRemaining == 0) {
					iterator.remove();
				}
			}
		}
	}

	private static void strike(ServerWorld level, Entity target, ServerPlayerEntity cause, float damage) {
		LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(level);
		if (lightning == null) {
			throw new IllegalStateException("Minecraft lightning bolt entity type is unavailable");
		}
		lightning.refreshPositionAndAngles(target.getX(), target.getY(), target.getZ(), 0, 0);
		lightning.setChanneler(cause);
		lightning.setCosmetic(true);
		if (!level.spawnEntity(lightning)) {
			throw new IllegalStateException("Failed to add lightning bolt to the world");
		}
		var damageSources = level.getDamageSources();
		target.damage(
				cause == null ? damageSources.create(DAMAGE_TYPE) : damageSources.create(DAMAGE_TYPE, cause),
				damage
		);
	}

	private static final class LightningSequence {
		private final ServerWorld level;
		private final Entity target;
		private final ServerPlayerEntity cause;
		private final float damage;
		private int strikesRemaining;
		private int ticksUntilStrike;

		private LightningSequence(
				ServerWorld level,
				Entity target,
				ServerPlayerEntity cause,
				float damage,
				int strikesRemaining
		) {
			this.level = level;
			this.target = target;
			this.cause = cause;
			this.damage = damage;
			this.strikesRemaining = strikesRemaining;
			this.ticksUntilStrike = 4;
		}
	}
}
