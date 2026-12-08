package dev.batista.unstacked.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.core.component.DataComponents")
public abstract class MaxStackComponentCodecMixin {
	@ModifyArg(
		method = "lambda$static$1",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ExtraCodecs;intRange(II)Lcom/mojang/serialization/Codec;"),
		index = 1
	)
	private static int unstacked$expandComponentMaximum(final int maximum) {
		return maximum == 99 ? Integer.MAX_VALUE : maximum;
	}
}
