package com.heavenexile.item;

import com.heavenexile.HeavenexileMod;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

public class ZhanYaoSwordItem extends SwordItem {
	private static final float EXTRA_DAMAGE = 13.0F;
	private static final float CRITICAL_EXTRA_DAMAGE = EXTRA_DAMAGE * 0.5F;
	private static final float LIGHTNING_DAMAGE = 10.0F;
	private static final RegistryKey<DamageType> LIGHTNING_DAMAGE_TYPE = RegistryKey.of(
			RegistryKeys.DAMAGE_TYPE,
			HeavenexileMod.id("zhanyaojian_lightning")
	);
	private static final RegistryKey<DamageType> BONUS_DAMAGE_TYPE = RegistryKey.of(
			RegistryKeys.DAMAGE_TYPE,
			HeavenexileMod.id("zhanyaojian_bonus")
	);

	public ZhanYaoSwordItem(Settings settings) {
		super(ToolMaterials.DIAMOND, 15, 2.0F, settings);
	}

	@Override
	public boolean canRepair(ItemStack stack, ItemStack ingredient) {
		return ingredient.isOf(Items.GOLD_INGOT);
	}

	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		boolean result = super.postHit(stack, target, attacker);
		if (attacker.getWorld().isClient) {
			return result;
		}

		strikeWithLightning(target, attacker);
		if (isCriticalHit(attacker)) {
			applySwordDamage(target, attacker, BONUS_DAMAGE_TYPE, CRITICAL_EXTRA_DAMAGE);
		}
		if (target.getGroup() == EntityGroup.UNDEAD) {
			applySwordDamage(target, attacker, BONUS_DAMAGE_TYPE, EXTRA_DAMAGE);
		}
		return result;
	}

	private static void strikeWithLightning(LivingEntity target, LivingEntity attacker) {
		if (!(attacker.getWorld() instanceof ServerWorld world)) {
			return;
		}

		LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
		if (lightning == null) {
			throw new IllegalStateException("Minecraft lightning bolt entity type is unavailable");
		}
		lightning.refreshPositionAndAngles(target.getX(), target.getY(), target.getZ(), 0, 0);
		lightning.setChanneler(attacker instanceof ServerPlayerEntity player ? player : null);
		lightning.setCosmetic(true);
		if (!world.spawnEntity(lightning)) {
			throw new IllegalStateException("Failed to add sword lightning to the world");
		}
		target.setOnFireFor(4);
		applySwordDamage(target, attacker, LIGHTNING_DAMAGE_TYPE, LIGHTNING_DAMAGE);
	}

	private boolean isCriticalHit(LivingEntity attacker) {
		if (!(attacker instanceof PlayerEntity player)) {
			return false;
		}
		return player.fallDistance > 0.0F
				&& !player.isOnGround()
				&& !player.isTouchingWater()
				&& !player.isClimbing();
	}

	private static void applySwordDamage(
			LivingEntity target,
			LivingEntity attacker,
			RegistryKey<DamageType> damageType,
			float amount
	) {
		target.damage(attacker.getDamageSources().create(damageType, attacker), amount);
	}
}
