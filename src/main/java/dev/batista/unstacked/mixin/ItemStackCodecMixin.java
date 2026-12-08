package dev.batista.unstacked.mixin;

import com.mojang.serialization.Codec;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.world.item.ItemStack")
public abstract class ItemStackCodecMixin {
	@ModifyArg(
		method = "lambda$static$1",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ExtraCodecs;intRange(II)Lcom/mojang/serialization/Codec;"),
		index = 1
	)
	private static int unstacked$expandItemCountCodec(final int maximum) {
		return maximum == 99 ? Integer.MAX_VALUE : maximum;
	}
}
