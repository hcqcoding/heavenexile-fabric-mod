package com.heavenexile.trade;

import com.heavenexile.HeavenexileMod;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapIcon;
import net.minecraft.item.map.MapState;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.village.VillagerProfession;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.Structure;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class ModTrades {
	public static final int MAX_SANQINGGONG_MAPS = 4;
	private static final String SANQINGGONG_MAP_MARKER = "heavenexile_sanqinggong_map";
	private static final String SANQINGGONG_MAP_TARGET = "heavenexile_sanqinggong_target";
	private static final long FAILED_SEARCH_CACHE_TICKS = 12000L;
	private static final int FAILED_SEARCH_CACHE_LIMIT = 256;
	private static final int MAP_SEARCH_RADIUS = 16;
	private static final int SEARCH_CENTER_OFFSET = 640;
	private static final int SANQINGGONG_DOOR_X_OFFSET = 65;
	private static final int SANQINGGONG_DOOR_Z_OFFSET = 89;
	private static final TagKey<Structure> SANQINGGONG_MAP_TARGETS =
			TagKey.of(RegistryKeys.STRUCTURE, HeavenexileMod.id("sanqinggong_map_targets"));
	private static final Map<ServerWorld, Map<Long, Long>> FAILED_SEARCH_CACHE = new WeakHashMap<>();

	private ModTrades() {
	}

	public static void initialize() {
		registerSanqinggongMap(3);
	}

	private static void registerSanqinggongMap(int level) {
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.CARTOGRAPHER, level, factories ->
				factories.add(ModTrades::createSanqinggongMap)
		);
	}

	public static synchronized TradeOffer createSanqinggongMap(Entity merchant, Random random) {
		if (!(merchant.getWorld() instanceof ServerWorld world)
				|| !world.getRegistryKey().equals(World.OVERWORLD)
				|| !(merchant instanceof VillagerEntity villager)
				|| villager.getVillagerData().getProfession() != VillagerProfession.CARTOGRAPHER) {
			return null;
		}

		for (TradeOffer offer : villager.getOffers()) {
			if (isSanqinggongMap(offer)) {
				return null;
			}
		}

		SanqinggongMapState state = SanqinggongMapState.get(world);
		SanqinggongMapState.Assignment assignment = state.getAssignment(villager.getUuid());
		if (assignment == null) {
			int slot = state.getAvailableSlot();
			if (slot < 0) {
				return null;
			}

			BlockPos anchor = state.getOrSetAnchor(villager.getBlockPos());
			BlockPos searchCenter = getSearchCenter(anchor, slot);
			BlockPos target = findSanqinggong(world, searchCenter);
			if (target == null || !state.addAssignment(villager.getUuid(), slot, target)) {
				return null;
			}
			assignment = new SanqinggongMapState.Assignment(slot, target);
		}

		ItemStack map = createSanqinggongMap(world, assignment.target());
		return new TradeOffer(
				new ItemStack(Items.EMERALD, 14),
				new ItemStack(Items.COMPASS),
				map,
				12,
				30,
				0.2F
		);
	}

	public static void releaseCartographerMap(Entity entity) {
		if (!(entity instanceof VillagerEntity villager)
				|| !(villager.getWorld() instanceof ServerWorld world)
				|| !world.getRegistryKey().equals(World.OVERWORLD)) {
			return;
		}
		SanqinggongMapState.get(world).releaseAssignment(villager.getUuid());
	}

	public static synchronized void refreshSanqinggongMap(VillagerEntity villager) {
		if (villager.getVillagerData().getProfession() != VillagerProfession.CARTOGRAPHER
				|| !(villager.getWorld() instanceof ServerWorld world)
				|| !world.getRegistryKey().equals(World.OVERWORLD)) {
			return;
		}

		TradeOfferList offers = villager.getOffers();
		int mapOfferIndex = -1;
		for (int index = 0; index < offers.size(); index++) {
			if (isSanqinggongMap(offers.get(index))) {
				if (mapOfferIndex < 0) {
					mapOfferIndex = index;
				} else {
					offers.remove(index--);
				}
			}
		}
		if (mapOfferIndex < 0) {
			TradeOffer mapOffer = createSanqinggongMap(villager, villager.getRandom());
			if (mapOffer != null) {
				offers.add(mapOffer);
			}
			return;
		}

		SanqinggongMapState state = SanqinggongMapState.get(world);
		SanqinggongMapState.Assignment assignment = state.getAssignment(villager.getUuid());
		if (assignment == null) {
			int slot = state.getAvailableSlot();
			if (slot < 0) {
				offers.remove(mapOfferIndex);
				return;
			}
			BlockPos anchor = state.getOrSetAnchor(villager.getBlockPos());
			BlockPos target = findSanqinggong(world, getSearchCenter(anchor, slot));
			if (target == null || !state.addAssignment(villager.getUuid(), slot, target)) {
				offers.remove(mapOfferIndex);
				return;
			}
			assignment = new SanqinggongMapState.Assignment(slot, target);
		}

		ItemStack sellItem = offers.get(mapOfferIndex).getSellItem();
		long storedTarget = sellItem.getNbt() != null
				&& sellItem.getNbt().contains(SANQINGGONG_MAP_TARGET, NbtElement.LONG_TYPE)
				? sellItem.getNbt().getLong(SANQINGGONG_MAP_TARGET)
				: Long.MIN_VALUE;
		if (storedTarget != assignment.target().asLong()) {
			TradeOffer oldOffer = offers.get(mapOfferIndex);
			TradeOffer updatedOffer = new TradeOffer(
					oldOffer.getOriginalFirstBuyItem().copy(),
					oldOffer.getSecondBuyItem().copy(),
					createSanqinggongMap(world, assignment.target()),
					oldOffer.getUses(),
					oldOffer.getMaxUses(),
					oldOffer.getMerchantExperience(),
					oldOffer.getPriceMultiplier()
			);
			updatedOffer.setSpecialPrice(oldOffer.getSpecialPrice());
			updatedOffer.updateDemandBonus();
			offers.set(mapOfferIndex, updatedOffer);
		}
	}

	private static BlockPos getSearchCenter(BlockPos anchor, int slot) {
		return switch (slot) {
			case 1 -> anchor.add(SEARCH_CENTER_OFFSET, 0, 0);
			case 2 -> anchor.add(-SEARCH_CENTER_OFFSET, 0, 0);
			case 3 -> anchor.add(0, 0, SEARCH_CENTER_OFFSET);
			default -> anchor;
		};
	}

	private static BlockPos findSanqinggong(ServerWorld world, BlockPos searchCenter) {
		long now = world.getTime();
		long regionKey = getSearchRegionKey(searchCenter);
		Map<Long, Long> failedSearches = FAILED_SEARCH_CACHE.computeIfAbsent(world, ignored -> new HashMap<>());
		Long lastFailure = failedSearches.get(regionKey);
		if (lastFailure != null) {
			if (now >= lastFailure && now - lastFailure < FAILED_SEARCH_CACHE_TICKS) {
				return null;
			}
			failedSearches.remove(regionKey);
		}

		BlockPos target = world.locateStructure(
				SANQINGGONG_MAP_TARGETS,
				searchCenter,
				MAP_SEARCH_RADIUS,
				true
		);
		if (target == null) {
			cacheFailedSearch(failedSearches, regionKey, now);
		}
		return target;
	}

	private static ItemStack createSanqinggongMap(ServerWorld world, BlockPos target) {
		BlockPos entrance = target.add(SANQINGGONG_DOOR_X_OFFSET, 0, SANQINGGONG_DOOR_Z_OFFSET);
		ItemStack map = FilledMapItem.createMap(world, entrance.getX(), entrance.getZ(), (byte) 2, true, true);
		FilledMapItem.fillExplorationMap(world, map);
		MapState mapState = FilledMapItem.getMapState(map, world);
		if (mapState == null) {
			throw new IllegalStateException("Created Sanqinggong map has no map state");
		}

		int markerLimit = 62 * (1 << mapState.scale);
		BlockPos visibleEntrance = new BlockPos(
				MathHelper.clamp(entrance.getX(), mapState.centerX - markerLimit, mapState.centerX + markerLimit),
				entrance.getY(),
				MathHelper.clamp(entrance.getZ(), mapState.centerZ - markerLimit, mapState.centerZ + markerLimit)
		);
		MapState.addDecorationsNbt(map, visibleEntrance, "+", MapIcon.Type.MANSION);
		map.setCustomName(Text.translatable("filled_map.heavenexile.sanqinggong"));
		map.getOrCreateNbt().putBoolean(SANQINGGONG_MAP_MARKER, true);
		map.getOrCreateNbt().putLong(SANQINGGONG_MAP_TARGET, target.asLong());
		return map;
	}

	public static boolean isSanqinggongMap(TradeOffer offer) {
		ItemStack stack = offer.getSellItem();
		return stack.getNbt() != null && stack.getNbt().getBoolean(SANQINGGONG_MAP_MARKER);
	}

	private static long getSearchRegionKey(BlockPos pos) {
		int regionX = Math.floorDiv(pos.getX() >> 4, 8);
		int regionZ = Math.floorDiv(pos.getZ() >> 4, 8);
		return ((long) regionX << 32) | (regionZ & 0xFFFFFFFFL);
	}

	private static void cacheFailedSearch(Map<Long, Long> failedSearches, long regionKey, long now) {
		if (failedSearches.size() >= FAILED_SEARCH_CACHE_LIMIT) {
			Long oldestRegion = null;
			long oldestTime = Long.MAX_VALUE;
			for (Map.Entry<Long, Long> entry : failedSearches.entrySet()) {
				if (entry.getValue() < oldestTime) {
					oldestTime = entry.getValue();
					oldestRegion = entry.getKey();
				}
			}
			if (oldestRegion != null) {
				failedSearches.remove(oldestRegion);
			}
		}
		failedSearches.put(regionKey, now);
	}
}
