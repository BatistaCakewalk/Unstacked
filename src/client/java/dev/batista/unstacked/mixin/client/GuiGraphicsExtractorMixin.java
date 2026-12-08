package dev.batista.unstacked.mixin.client;

import dev.batista.unstacked.util.NumberParser;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
	@Shadow
	public abstract void text(Font font, String text, int x, int y, int color, boolean dropShadow);

	/** Renders large slot counts compactly while preserving explicit caller text. */
	@Overwrite
	private void itemCount(final Font font, final ItemStack itemStack, final int x, final int y, @Nullable final String countText) {
		if (itemStack.getCount() != 1 || countText != null) {
			String amount = countText == null ? NumberParser.abbreviate(itemStack.getCount()) : countText;
			this.text(font, amount, x + 19 - 2 - font.width(amount), y + 6 + 3, -1, true);
		}
	}
}
