package com.heavenexile.item;

import com.heavenexile.HeavenexileMod;
import com.heavenexile.block.ModBlocks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;

public class ModItems {
	public static final Item YELLOWPAPER = register(
			"yellowpaper",
			new Item(new Item.Settings())
	);
	public static final Item WULEIFU = register(
			"wuleifu",
			new WuleifuItem(new Item.Settings().maxCount(64))
	);
	public static final Item SHENXINGFU = register(
			"shenxingfu",
			new ShenxingfuItem(new Item.Settings().maxCount(64))
	);
	public static final Item GAIYIN_WULEIFU = register(
			"gaiyinwuleifu",
			new WuleifuItem(new Item.Settings().maxCount(64), 1.5F)
	);
	public static final Item GAIYIN_SHENXINGFU = register(
			"gaiyinshenxingfu",
			new ShenxingfuItem(new Item.Settings().maxCount(64), 1.5F)
	);
	public static final Item ZHANYAOJIAN = register(
			"zhanyaojian",
			new ZhanYaoSwordItem(new Item.Settings())
	);
	public static final Item YANGPINGZHIDUGONGYIN = register(
			"yangpingzhidugongyin",
			new Item(new Item.Settings().maxCount(1))
	);
	public static final ItemGroup HEAVENEXILE_GROUP = registerGroup();

	private static Item register(String name, Item item) {
		return Registry.register(Registries.ITEM, HeavenexileMod.id(name), item);
	}

	private static ItemGroup registerGroup() {
		ItemGroup group = FabricItemGroup.builder()
				.icon(() -> new ItemStack(ZHANYAOJIAN))
				.displayName(Text.translatable("itemGroup.heavenexile.main"))
				.entries((displayContext, entries) -> {
					entries.add(YELLOWPAPER);
					entries.add(WULEIFU);
					entries.add(SHENXINGFU);
					entries.add(GAIYIN_WULEIFU);
					entries.add(GAIYIN_SHENXINGFU);
					entries.add(ZHANYAOJIAN);
					entries.add(YANGPINGZHIDUGONGYIN);
					entries.add(ModBlocks.FATAI_ITEM);
				})
				.build();
		return Registry.register(Registries.ITEM_GROUP, HeavenexileMod.id("main"), group);
	}

	public static void initialize() {
		HeavenexileMod.LOGGER.info("Registered Heaven Exile items");
	}

	public static void tick(MinecraftServer server) {
		WuleifuItem.tick();
		ShenxingfuItem.tick(server);
	}
}
