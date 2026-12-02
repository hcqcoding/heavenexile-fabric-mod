package com.heavenexile.trade;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class SanqinggongMapState extends PersistentState {
	public static final String STATE_ID = "heavenexile_sanqinggong_map_assignments";
	private static final String ASSIGNMENTS_KEY = "assignments";
	private static final String ANCHOR_KEY = "anchor";

	private final Map<UUID, Assignment> assignments = new LinkedHashMap<>();
	private BlockPos anchor;

	public static SanqinggongMapState get(ServerWorld world) {
		return world.getPersistentStateManager().getOrCreate(
				SanqinggongMapState::fromNbt,
				SanqinggongMapState::new,
				STATE_ID
		);
	}

	private static SanqinggongMapState fromNbt(NbtCompound nbt) {
		SanqinggongMapState state = new SanqinggongMapState();
		if (nbt.contains(ANCHOR_KEY, NbtElement.LONG_TYPE)) {
			state.anchor = BlockPos.fromLong(nbt.getLong(ANCHOR_KEY));
		}

		NbtList assignments = nbt.getList(ASSIGNMENTS_KEY, NbtElement.COMPOUND_TYPE);
		for (NbtElement element : assignments) {
			NbtCompound entry = (NbtCompound) element;
			if (!entry.containsUuid("villager") || !entry.contains("slot", NbtElement.INT_TYPE)
					|| !entry.contains("target", NbtElement.LONG_TYPE)) {
				continue;
			}

			int slot = entry.getInt("slot");
			if (slot >= 0 && slot < ModTrades.MAX_SANQINGGONG_MAPS) {
				state.assignments.put(
						entry.getUuid("villager"),
						new Assignment(slot, BlockPos.fromLong(entry.getLong("target")))
				);
			}
		}
		return state;
	}

	public Assignment getAssignment(UUID villager) {
		return assignments.get(villager);
	}

	public int getAvailableSlot() {
		for (int slot = 0; slot < ModTrades.MAX_SANQINGGONG_MAPS; slot++) {
			boolean occupied = false;
			for (Assignment assignment : assignments.values()) {
				if (assignment.slot() == slot) {
					occupied = true;
					break;
				}
			}
			if (!occupied) {
				return slot;
			}
		}
		return -1;
	}

	public BlockPos getOrSetAnchor(BlockPos proposedAnchor) {
		if (anchor == null) {
			anchor = proposedAnchor.toImmutable();
			markDirty();
		}
		return anchor;
	}

	public boolean addAssignment(UUID villager, int slot, BlockPos target) {
		if (assignments.size() >= ModTrades.MAX_SANQINGGONG_MAPS
				|| assignments.containsKey(villager)
				|| assignments.values().stream().anyMatch(assignment ->
						assignment.slot() == slot || assignment.target().equals(target))) {
			return false;
		}

		assignments.put(villager, new Assignment(slot, target.toImmutable()));
		markDirty();
		return true;
	}

	public void releaseAssignment(UUID villager) {
		if (assignments.remove(villager) != null) {
			markDirty();
		}
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		if (anchor != null) {
			nbt.putLong(ANCHOR_KEY, anchor.asLong());
		}

		NbtList list = new NbtList();
		for (Map.Entry<UUID, Assignment> assignment : assignments.entrySet()) {
			NbtCompound entry = new NbtCompound();
			entry.putUuid("villager", assignment.getKey());
			entry.putInt("slot", assignment.getValue().slot());
			entry.putLong("target", assignment.getValue().target().asLong());
			list.add(entry);
		}
		nbt.put(ASSIGNMENTS_KEY, list);
		return nbt;
	}

	public record Assignment(int slot, BlockPos target) {
	}
}
