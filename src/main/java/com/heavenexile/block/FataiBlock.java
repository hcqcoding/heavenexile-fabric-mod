package com.heavenexile.block;

import com.heavenexile.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class FataiBlock extends Block {
	public static final BooleanProperty HAS_SEAL = BooleanProperty.of("has_seal");
	private static final VoxelShape SHAPE = VoxelShapes.union(
			VoxelShapes.cuboid(0, 0.75, 0, 1, 1, 1),
			VoxelShapes.cuboid(0.0625, 0, 0.0625, 0.25, 0.75, 0.25),
			VoxelShapes.cuboid(0.75, 0, 0.0625, 0.9375, 0.75, 0.25),
			VoxelShapes.cuboid(0.0625, 0, 0.75, 0.25, 0.75, 0.9375),
			VoxelShapes.cuboid(0.75, 0, 0.75, 0.9375, 0.75, 0.9375)
	);

	public FataiBlock(Settings settings) {
		super(settings);
		setDefaultState(getDefaultState().with(HAS_SEAL, false));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(HAS_SEAL);
	}

	@Override
	public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
		return SHAPE;
	}

	@Override
	public VoxelShape getCullingShape(BlockState state, BlockView world, BlockPos pos) {
		return SHAPE;
	}

	@Override
	public ActionResult onUse(
			BlockState state,
			World world,
			BlockPos pos,
			PlayerEntity player,
			Hand hand,
			BlockHitResult hit
	) {
		ItemStack held = player.getStackInHand(hand);
		if (state.get(HAS_SEAL) && (held.isEmpty() || held.isOf(ModItems.YANGPINGZHIDUGONGYIN))) {
			if (!world.isClient) {
				world.setBlockState(
						pos,
						state.with(HAS_SEAL, false),
						Block.NOTIFY_NEIGHBORS | Block.NOTIFY_LISTENERS
				);
				giveOrDrop(player, new ItemStack(ModItems.YANGPINGZHIDUGONGYIN));
			}
			return ActionResult.success(world.isClient);
		}

		if (!state.get(HAS_SEAL) && held.isOf(ModItems.YANGPINGZHIDUGONGYIN)) {
			if (!world.isClient) {
				world.setBlockState(
						pos,
						state.with(HAS_SEAL, true),
						Block.NOTIFY_NEIGHBORS | Block.NOTIFY_LISTENERS
				);
				if (!player.getAbilities().creativeMode) {
					held.decrement(1);
				}
			}
			return ActionResult.success(world.isClient);
		}

		if (!state.get(HAS_SEAL)) {
			return ActionResult.PASS;
		}

		ItemStack stamped;
		if (held.isOf(ModItems.WULEIFU)) {
			stamped = new ItemStack(ModItems.GAIYIN_WULEIFU);
		} else if (held.isOf(ModItems.SHENXINGFU)) {
			stamped = new ItemStack(ModItems.GAIYIN_SHENXINGFU);
		} else {
			return ActionResult.PASS;
		}

		if (!world.isClient) {
			if (player.getAbilities().creativeMode) {
				giveOrDrop(player, stamped);
			} else if (held.getCount() == 1) {
				player.setStackInHand(hand, stamped);
			} else {
				held.decrement(1);
				giveOrDrop(player, stamped);
			}
		}
		return ActionResult.success(world.isClient);
	}

	private static void giveOrDrop(PlayerEntity player, ItemStack stack) {
		if (!player.getInventory().insertStack(stack)) {
			player.dropItem(stack, false);
		}
	}
}
