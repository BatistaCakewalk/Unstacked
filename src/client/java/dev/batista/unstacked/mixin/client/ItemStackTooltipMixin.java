package dev.batista.unstacked.mixin.client;

import dev.batista.unstacked.util.NumberParser;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin {
	@Inject(method = "getTooltipLines", at = @At("RETURN"), cancellable = true)
	private void unstacked$appendExactCount(final Item.TooltipContext context, @Nullable final Player player,
		final TooltipFlag tooltipFlag, final CallbackInfoReturnable<List<Component>> cir) {
		ItemStack stack = (ItemStack)(Object)this;
		if (stack.getCount() > 1) {
			List<Component> lines = new ArrayList<>(cir.getReturnValue());
			lines.add(Component.literal("Count: " + stack.getCount()));
			cir.setReturnValue(lines);
		}
	}
}
