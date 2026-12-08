package dev.batista.unstacked.mixin;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.GiveCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(GiveCommand.class)
public abstract class GiveCommandMixin {
	@Inject(method = "giveItem", at = @At("HEAD"), cancellable = true)
	private static void unstacked$saturateMaxAllowedCount(final CommandSourceStack source, final ItemInput input,
		final Collection<ServerPlayer> players, final int count, final CallbackInfoReturnable<Integer> cir)
		throws CommandSyntaxException {
		ItemStack prototype = input.createItemStack(1);
		int maxStackSize = prototype.getMaxStackSize();
		int maxAllowedCount = (int)Math.min((long)maxStackSize * 100L, Integer.MAX_VALUE);
		if (count > maxAllowedCount) {
			source.sendFailure(Component.translatable("commands.give.failed.toomanyitems", maxAllowedCount, prototype.getDisplayName()));
			cir.setReturnValue(0);
			return;
		}

		for (ServerPlayer player : players) {
			int remaining = count;
			while (remaining > 0) {
				int size = Math.min(maxStackSize, remaining);
				remaining -= size;
				ItemStack toAdd = prototype.copyWithCount(size);
				boolean added = player.getInventory().add(toAdd);
				if (added && toAdd.isEmpty()) {
					ItemEntity fake = player.drop(prototype.copy(), false, Prediction.SERVER_ONLY);
					if (fake != null) fake.makeFakeItem();
					player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_PICKUP,
						SoundSource.PLAYERS, 0.2F,
						((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
					player.containerMenu.broadcastChanges();
				} else {
					ItemEntity drop = player.drop(toAdd, false, Prediction.SERVER_ONLY);
					if (drop != null) {
						drop.setNoPickUpDelay();
						drop.setTarget(player.getUUID());
					}
				}
			}
		}

		if (players.size() == 1) {
			ServerPlayer player = players.iterator().next();
			source.sendSuccess(() -> Component.translatable("commands.give.success.single", count,
				prototype.getDisplayName(), player.getDisplayName()), true);
		} else {
			source.sendSuccess(() -> Component.translatable("commands.give.success.single", count,
				prototype.getDisplayName(), players.size()), true);
		}
		cir.setReturnValue(players.size());
	}
}
