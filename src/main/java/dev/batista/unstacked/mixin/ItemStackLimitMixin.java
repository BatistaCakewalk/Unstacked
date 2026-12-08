package dev.batista.unstacked.mixin;

import dev.batista.unstacked.config.UnstackedConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ItemStack.class)
public abstract class ItemStackLimitMixin {
	/** Supplies a concrete class implementation so callers dispatch through Unstacked's configured limit. */
	public int getMaxStackSize() {
		ItemStack stack = (ItemStack)(Object)this;
		int vanillaLimit = stack.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
		return UnstackedConfig.stackLimitFor(stack.getItem(), vanillaLimit);
	}
}
