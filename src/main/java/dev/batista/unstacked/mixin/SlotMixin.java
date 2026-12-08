package dev.batista.unstacked.mixin;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {
	@Inject(method = "getMaxStackSize()I", at = @At("RETURN"), cancellable = true)
	private void unstacked$removeVanillaContainerCeiling(final CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(Integer.MAX_VALUE);
	}

	@Inject(method = "getMaxStackSize(Lnet/minecraft/world/item/ItemStack;)I", at = @At("RETURN"), cancellable = true)
	private void unstacked$useConfiguredItemLimit(final ItemStack stack, final CallbackInfoReturnable<Integer> cir) {
		Slot slot = (Slot)(Object)this;
		cir.setReturnValue(Math.min(slot.getMaxStackSize(), stack.getMaxStackSize()));
	}
}
