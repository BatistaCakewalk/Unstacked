package dev.batista.unstacked.mixin;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.Containers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(Containers.class)
public abstract class ContainersMixin {
	/** Drops one entity per inventory slot instead of splitting huge stacks into piles of 10–30. */
	@Overwrite
	public static void dropItemStack(final Level level, final double x, final double y, final double z, final ItemStack itemStack) {
		if (itemStack.isEmpty()) return;

		double itemWidth = EntityTypes.ITEM.getWidth();
		double centerRange = 1.0 - itemWidth;
		double halfWidth = itemWidth / 2.0;
		RandomSource random = level.getRandom();
		double dropX = Math.floor(x) + random.nextDouble() * centerRange + halfWidth;
		double dropY = Math.floor(y) + random.nextDouble() * centerRange;
		double dropZ = Math.floor(z) + random.nextDouble() * centerRange + halfWidth;

		ItemStack droppedStack = itemStack.copy();
		itemStack.setCount(0);
		ItemEntity entity = new ItemEntity(level, dropX, dropY, dropZ, droppedStack);
		entity.setDeltaMovement(random.triangle(0.0, 0.11485000171139836),
			random.triangle(0.2, 0.11485000171139836), random.triangle(0.0, 0.11485000171139836));
		level.addFreshEntity(entity);
	}
}
