package com.heavenexile.mixin;

import com.heavenexile.worldgen.ModStructures;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PoolStructurePiece.class)
public abstract class SanqinggongObstacleClearMixin {
	private static final int HEAVENEXILE_FOUNDATION_DEPTH = 5;

	@Inject(
			method = "generate(Lnet/minecraft/world/StructureWorldAccess;Lnet/minecraft/world/gen/StructureAccessor;Lnet/minecraft/world/gen/chunk/ChunkGenerator;Lnet/minecraft/util/math/random/Random;Lnet/minecraft/util/math/BlockBox;Lnet/minecraft/util/math/ChunkPos;Lnet/minecraft/util/math/BlockPos;)V",
			at = @At("HEAD")
	)
	private void heavenexile$clearSanqinggongObstructions(
			StructureWorldAccess world,
			StructureAccessor structureAccessor,
			ChunkGenerator chunkGenerator,
			Random random,
			BlockBox chunkBox,
			ChunkPos chunkPos,
			BlockPos pivot,
			CallbackInfo callbackInfo
	) {
		PoolStructurePiece piece = (PoolStructurePiece) (Object) this;
		if (!heavenexile$isSanqinggongPiece(piece)) {
			return;
		}

		BlockBox bounds = piece.getBoundingBox();
		int minX = Math.max(bounds.getMinX(), chunkBox.getMinX());
		int maxX = Math.min(bounds.getMaxX(), chunkBox.getMaxX());
		int minZ = Math.max(bounds.getMinZ(), chunkBox.getMinZ());
		int maxZ = Math.min(bounds.getMaxZ(), chunkBox.getMaxZ());
		int maxY = Math.min(bounds.getMaxY(), chunkBox.getMaxY());
		BlockPos.Mutable pos = new BlockPos.Mutable();

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				int terrainY = world.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, x, z);
				int minY = Math.max(chunkBox.getMinY(), Math.min(terrainY, piece.getPos().getY()));
				for (int y = minY; y <= maxY; y++) {
					pos.set(x, y, z);
					if (!world.getBlockState(pos).isAir()) {
						world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
					}
				}
			}
		}
	}

	@Inject(
			method = "generate(Lnet/minecraft/world/StructureWorldAccess;Lnet/minecraft/world/gen/StructureAccessor;Lnet/minecraft/world/gen/chunk/ChunkGenerator;Lnet/minecraft/util/math/random/Random;Lnet/minecraft/util/math/BlockBox;Lnet/minecraft/util/math/ChunkPos;Lnet/minecraft/util/math/BlockPos;)V",
			at = @At("TAIL")
	)
	private void heavenexile$buildCobblestoneFoundation(
			StructureWorldAccess world,
			StructureAccessor structureAccessor,
			ChunkGenerator chunkGenerator,
			Random random,
			BlockBox chunkBox,
			ChunkPos chunkPos,
			BlockPos pivot,
			CallbackInfo callbackInfo
	) {
		PoolStructurePiece piece = (PoolStructurePiece) (Object) this;
		if (!heavenexile$isSanqinggongPiece(piece)) {
			return;
		}

		BlockBox bounds = piece.getBoundingBox();
		int minX = Math.max(bounds.getMinX(), chunkBox.getMinX());
		int maxX = Math.min(bounds.getMaxX(), chunkBox.getMaxX());
		int minZ = Math.max(bounds.getMinZ(), chunkBox.getMinZ());
		int maxZ = Math.min(bounds.getMaxZ(), chunkBox.getMaxZ());
		int minY = Math.max(world.getBottomY(), bounds.getMinY() - HEAVENEXILE_FOUNDATION_DEPTH);
		int maxY = Math.min(chunkBox.getMaxY(), bounds.getMinY() - 1);
		minY = Math.max(minY, chunkBox.getMinY());
		BlockPos.Mutable pos = new BlockPos.Mutable();

		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				for (int y = minY; y <= maxY; y++) {
					pos.set(x, y, z);
					BlockState state = world.getBlockState(pos);
					if (state.isAir() || state.isOf(Blocks.GRASS_BLOCK)) {
						world.setBlockState(pos, Blocks.COBBLESTONE.getDefaultState(), Block.NOTIFY_LISTENERS);
					}
				}
			}
		}
	}

	@Unique
	private boolean heavenexile$isSanqinggongPiece(PoolStructurePiece piece) {
		if (!(piece.getPoolElement() instanceof SinglePoolElement element)) {
			return false;
		}

		SinglePoolElementAccessor accessor = (SinglePoolElementAccessor) element;
		return accessor.heavenexile$getLocation().left().filter(ModStructures.SANQINGGONG_ID::equals).isPresent();
	}
}
