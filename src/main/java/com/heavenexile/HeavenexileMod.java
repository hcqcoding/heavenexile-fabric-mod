package com.heavenexile;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.item.ItemStack;

import com.heavenexile.block.ModBlocks;
import com.heavenexile.item.ModItems;
import com.heavenexile.item.WuleifuItem;
import com.heavenexile.trade.ModTrades;
import com.heavenexile.worldgen.ModStructures;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HeavenexileMod implements ModInitializer {
	public static final String MOD_ID = "heavenexile";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModBlocks.initialize();
		ModItems.initialize();
		ModStructures.initialize();
		ModTrades.initialize();
		ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> ModTrades.releaseCartographerMap(entity));
		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			ItemStack stack = player.getStackInHand(hand);
			if (!stack.isOf(ModItems.WULEIFU) && !stack.isOf(ModItems.GAIYIN_WULEIFU)) {
				return ActionResult.PASS;
			}
			return WuleifuItem.useOnEntity(stack, player, entity, level);
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> ModItems.tick(server));
	}

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}
}
