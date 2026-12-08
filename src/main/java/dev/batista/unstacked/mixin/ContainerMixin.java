package dev.batista.unstacked.mixin;

import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Container.class)
public interface ContainerMixin {
	/** Removes the container-wide vanilla 99 cap; item and specialized slot limits still apply. */
	@Overwrite
	default int getMaxStackSize() {
		return Integer.MAX_VALUE;
	}
}
