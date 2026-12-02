package com.heavenexile.worldgen;

import com.heavenexile.HeavenexileMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.structure.StructureType;

public final class ModStructures {
	public static final Identifier SANQINGGONG_ID = HeavenexileMod.id("sanqinggong");
	public static final Identifier SANQINGGONG_POOL_ID = HeavenexileMod.id("sanqinggong/start");
	public static final StructureType<SanqinggongStructure> SANQINGGONG =
			Registry.register(Registries.STRUCTURE_TYPE, SANQINGGONG_ID, () -> SanqinggongStructure.CODEC);

	private ModStructures() {
	}

	public static void initialize() {
	}
}
