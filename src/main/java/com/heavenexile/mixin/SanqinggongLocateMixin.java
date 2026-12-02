package com.heavenexile.mixin;

import com.heavenexile.worldgen.SanqinggongStructure;
import com.mojang.datafixers.util.Pair;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.command.LocateCommand;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LocateCommand.class)
public abstract class SanqinggongLocateMixin {
	private static final int HEAVENEXILE_DOOR_X_OFFSET = 65;
	private static final int HEAVENEXILE_FRONT_OF_DOOR_Z_OFFSET = 90;

	@ModifyArg(
			method = "executeLocateStructure",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/server/command/LocateCommand;sendCoordinates(Lnet/minecraft/server/command/ServerCommandSource;Lnet/minecraft/command/argument/RegistryPredicateArgumentType$RegistryPredicate;Lnet/minecraft/util/math/BlockPos;Lcom/mojang/datafixers/util/Pair;Ljava/lang/String;ZLjava/time/Duration;)I"
			),
			index = 3
	)
	private static Pair<BlockPos, ? extends RegistryEntry<?>> heavenexile$locateSanqinggongDoor(
			Pair<BlockPos, ? extends RegistryEntry<?>> result
	) {
		if (result == null || !(result.getSecond().value() instanceof SanqinggongStructure)) {
			return result;
		}

		BlockPos structureOrigin = result.getFirst();
		BlockPos positionInFrontOfDoor = structureOrigin.add(
				HEAVENEXILE_DOOR_X_OFFSET,
				0,
				HEAVENEXILE_FRONT_OF_DOOR_Z_OFFSET
		);
		return Pair.of(positionInFrontOfDoor, result.getSecond());
	}
}
