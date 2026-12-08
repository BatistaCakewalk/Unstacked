package dev.batista.unstacked.mixin;

import dev.batista.unstacked.config.UnstackedConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(ItemInstance.class)
public interface ItemInstanceMixin {
	/** Applies the server's configured maximum after reading the stack's vanilla component. */
	@Overwrite
	default int getMaxStackSize() {
		ItemInstance instance = (ItemInstance)(Object)this;
		int vanillaLimit = instance.getOrDefault(DataComponents.MAX_STACK_SIZE, 1);
		return UnstackedConfig.stackLimitFor(instance.typeHolder().value(), vanillaLimit);
	}
}
