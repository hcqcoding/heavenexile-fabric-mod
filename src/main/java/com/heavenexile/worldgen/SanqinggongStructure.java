package com.heavenexile.worldgen;

import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiecesCollector;
import net.minecraft.structure.pool.EmptyPoolElement;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.structure.Structure;
import net.minecraft.world.gen.structure.StructureType;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.WeakHashMap;

public final class SanqinggongStructure extends Structure {
	public static final com.mojang.serialization.Codec<SanqinggongStructure> CODEC =
			Structure.createCodec(SanqinggongStructure::new);
	private static final int MAX_TERRAIN_VARIATION = 3;
	private static final int STRUCTURE_HEIGHT = 38;
	private static final int MAX_CACHED_GROUND_LEVELS = 2048;
	private static final int[][] FOOTPRINT_SAMPLES = {
			{0, 0}, {129, 0}, {0, 89}, {129, 89}, {64, 44}
	};
	private static final Map<ChunkGenerator, Map<Long, OptionalInt>> GROUND_LEVEL_CACHE = new WeakHashMap<>();

	public SanqinggongStructure(Config config) {
		super(config);
	}

	@Override
	protected Optional<StructurePosition> getStructurePosition(Context context) {
		int originX = context.chunkPos().getStartX();
		int originZ = context.chunkPos().getStartZ();
		OptionalInt groundLevel = findGroundLevel(context, originX, originZ);
		if (groundLevel.isEmpty()) {
			return Optional.empty();
		}

		Registry<StructurePool> pools = context.dynamicRegistryManager().get(RegistryKeys.TEMPLATE_POOL);
		StructurePool pool = pools.get(ModStructures.SANQINGGONG_POOL_ID);
		if (pool == null) {
			throw new IllegalStateException("Missing structure pool " + ModStructures.SANQINGGONG_POOL_ID);
		}

		StructurePoolElement element = pool.getRandomElement(context.random());
		if (element == EmptyPoolElement.INSTANCE) {
			throw new IllegalStateException("Sanqinggong structure pool has no template element");
		}

		BlockPos origin = new BlockPos(
				originX,
				groundLevel.getAsInt(),
				originZ
		);
		BlockRotation rotation = BlockRotation.NONE;
		BlockBox boundingBox = element.getBoundingBox(context.structureTemplateManager(), origin, rotation);

		return Optional.of(new StructurePosition(origin, pieces -> pieces.addPiece(
				new PoolStructurePiece(context.structureTemplateManager(), element, origin, 0, rotation, boundingBox)
		)));
	}

	private static OptionalInt findGroundLevel(Context context, int originX, int originZ) {
		ChunkGenerator generator = context.chunkGenerator();
		long key = BlockPos.asLong(originX, 0, originZ);
		synchronized (GROUND_LEVEL_CACHE) {
			Map<Long, OptionalInt> cache = GROUND_LEVEL_CACHE.get(generator);
			OptionalInt cached = cache == null ? null : cache.get(key);
			if (cached != null) {
				return cached;
			}
		}

		OptionalInt result = calculateGroundLevel(context, originX, originZ);
		synchronized (GROUND_LEVEL_CACHE) {
			Map<Long, OptionalInt> cache = GROUND_LEVEL_CACHE.computeIfAbsent(
					generator,
					ignored -> new LinkedHashMap<>(MAX_CACHED_GROUND_LEVELS, 0.75F, true)
			);
			cache.put(key, result);
			if (cache.size() > MAX_CACHED_GROUND_LEVELS) {
				Long oldestKey = cache.keySet().iterator().next();
				cache.remove(oldestKey);
			}
		}
		return result;
	}

	private static OptionalInt calculateGroundLevel(Context context, int originX, int originZ) {
		int minHeight = Integer.MAX_VALUE;
		int maxHeight = Integer.MIN_VALUE;

		for (int[] sample : FOOTPRINT_SAMPLES) {
			int x = originX + sample[0];
			int z = originZ + sample[1];
			int groundHeight = context.chunkGenerator().getHeight(
					x, z, Heightmap.Type.OCEAN_FLOOR_WG, context.world(), context.noiseConfig()
			);
			minHeight = Math.min(minHeight, groundHeight);
			maxHeight = Math.max(maxHeight, groundHeight);
			if (maxHeight - minHeight > MAX_TERRAIN_VARIATION) {
				return OptionalInt.empty();
			}

			int surfaceHeight = context.chunkGenerator().getHeight(
					x, z, Heightmap.Type.WORLD_SURFACE_WG, context.world(), context.noiseConfig()
			);
			if (surfaceHeight <= context.world().getBottomY() || surfaceHeight > groundHeight) {
				return OptionalInt.empty();
			}
		}

		if (maxHeight - minHeight > MAX_TERRAIN_VARIATION
				|| minHeight + STRUCTURE_HEIGHT > context.world().getTopY()) {
			return OptionalInt.empty();
		}

		return OptionalInt.of(minHeight);
	}

	@Override
	public StructureType<?> getType() {
		return ModStructures.SANQINGGONG;
	}
}
