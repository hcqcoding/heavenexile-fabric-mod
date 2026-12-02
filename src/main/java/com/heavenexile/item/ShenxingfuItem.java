package com.heavenexile.item;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class ShenxingfuItem extends Item {
	private static final int DURATION_TICKS = 20 * 60;
	private static final UUID SPEED_MODIFIER_UUID =
			UUID.fromString("b0a0d09f-6f2b-4e7d-bc81-6a2a1e7318ce");
	private static final Map<UUID, ActiveEffect> ACTIVE_EFFECTS = new HashMap<>();
	private final float powerMultiplier;

	public ShenxingfuItem(Settings settings) {
		this(settings, 1.0F);
	}

	public ShenxingfuItem(Settings settings, float powerMultiplier) {
		super(settings);
		this.powerMultiplier = powerMultiplier;
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);

		if (world.isClient) {
			return TypedActionResult.success(stack);
		}
		if (!(world instanceof ServerWorld serverWorld) ||
				!(user instanceof ServerPlayerEntity serverPlayer)) {
			return TypedActionResult.pass(stack);
		}

		activate(serverPlayer, serverWorld);
		if (!user.getAbilities().creativeMode) {
			stack.decrement(1);
		}
		return TypedActionResult.consume(stack);
	}

	public static void tick(MinecraftServer server) {
		Iterator<Map.Entry<UUID, ActiveEffect>> iterator = ACTIVE_EFFECTS.entrySet().iterator();
		while (iterator.hasNext()) {
			Map.Entry<UUID, ActiveEffect> entry = iterator.next();
			UUID playerId = entry.getKey();
			ActiveEffect effect = entry.getValue();
			ServerPlayerEntity player = server.getPlayerManager().getPlayer(playerId);

			if (player == null) {
				iterator.remove();
				continue;
			}

			if (player.getWorld().getTime() >= effect.endTick) {
				removeSpeedModifier(player);
				iterator.remove();
				continue;
			}

			int foodLevel = player.getHungerManager().getFoodLevel();
			if (foodLevel < effect.foodLevel) {
				player.getHungerManager().setFoodLevel(effect.foodLevel);
			} else {
				effect.foodLevel = foodLevel;
			}

			float saturationLevel = player.getHungerManager().getSaturationLevel();
			if (saturationLevel < effect.saturationLevel) {
				player.getHungerManager().setSaturationLevel(effect.saturationLevel);
			} else {
				effect.saturationLevel = saturationLevel;
			}
			player.getHungerManager().setExhaustion(0.0F);
		}
	}

	public static void applyJumpBoost(PlayerEntity player) {
		if (!player.isSprinting()) {
			return;
		}

		ActiveEffect effect = ACTIVE_EFFECTS.get(player.getUuid());
		if (effect == null) {
			return;
		}

		Vec3d velocity = player.getVelocity();
		double multiplier = 2.0D * effect.power;
		player.setVelocity(velocity.x * multiplier, velocity.y, velocity.z * multiplier);
		player.velocityModified = true;
	}

	private void activate(ServerPlayerEntity player, ServerWorld world) {
		UUID playerId = player.getUuid();
		float power = powerMultiplier;
		ActiveEffect existing = ACTIVE_EFFECTS.get(playerId);
		float activePower = existing == null ? power : Math.max(existing.power, power);
		ActiveEffect effect = existing == null
				? new ActiveEffect(
						world.getTime() + (long)(DURATION_TICKS * power),
						player.getHungerManager().getFoodLevel(),
						player.getHungerManager().getSaturationLevel(),
						activePower
				)
				: existing.withEndTick(world.getTime() + (long)(DURATION_TICKS * power), activePower);
		ACTIVE_EFFECTS.put(playerId, effect);

		EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (speed != null) {
			speed.removeModifier(SPEED_MODIFIER_UUID);
			speed.addTemporaryModifier(new EntityAttributeModifier(
					SPEED_MODIFIER_UUID,
					"Shenxingfu speed boost",
					2.0D * activePower - 1.0D,
					EntityAttributeModifier.Operation.MULTIPLY_TOTAL
			));
		}
	}

	private static void removeSpeedModifier(ServerPlayerEntity player) {
		EntityAttributeInstance speed = player.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
		if (speed != null) {
			speed.removeModifier(SPEED_MODIFIER_UUID);
		}
	}

	private static final class ActiveEffect {
		private final long endTick;
		private int foodLevel;
		private float saturationLevel;
		private final float power;

		private ActiveEffect(long endTick, int foodLevel, float saturationLevel, float power) {
			this.endTick = endTick;
			this.foodLevel = foodLevel;
			this.saturationLevel = saturationLevel;
			this.power = power;
		}

		private ActiveEffect withEndTick(long newEndTick, float newPower) {
			return new ActiveEffect(newEndTick, foodLevel, saturationLevel, newPower);
		}
	}
}
