package dev.batista.unstacked.mixin;

import dev.batista.unstacked.config.UnstackedConfig;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMixin {
	@Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true)
	private void unstacked$applyDefaultLimit(final CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(UnstackedConfig.stackLimitFor((Item)(Object)this, cir.getReturnValue()));
	}
}
