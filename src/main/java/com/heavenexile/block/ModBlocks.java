package com.heavenexile.block;

import com.heavenexile.HeavenexileMod;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModBlocks {
	public static final Block FATAI = registerBlock(
			"fatai",
			new FataiBlock(AbstractBlock.Settings.copy(Blocks.SPRUCE_PLANKS).strength(2.0F))
	);
	public static final Item FATAI_ITEM = Registry.register(
			Registries.ITEM,
			HeavenexileMod.id("fatai"),
			new BlockItem(FATAI, new Item.Settings())
	);

	private ModBlocks() {
	}

	private static Block registerBlock(String name, Block block) {
		return Registry.register(Registries.BLOCK, HeavenexileMod.id(name), block);
	}

	public static void initialize() {
		HeavenexileMod.LOGGER.info("Registered Heaven Exile blocks");
	}
}
