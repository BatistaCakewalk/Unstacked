package dev.batista.unstacked.entity;

import dev.batista.unstacked.config.UnstackedConfig;
import dev.batista.unstacked.util.NumberParser;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.ArrayList;

/** Periodically consolidates item drops so large piles do not create one entity per item. */
public final class ItemEntityMerger {
	private ItemEntityMerger() {
	}

	public static void register() {
		ServerTickEvents.END_LEVEL_TICK.register(ItemEntityMerger::mergeWorld);
	}

	private static void mergeWorld(ServerLevel level) {
		if (level.getServer().getTickCount() % 5 != 0) return;
		UnstackedConfig.Settings settings = UnstackedConfig.get();
		boolean unlimitedRadius = settings.mergeRadius == NumberParser.UNLIMITED_RADIUS;
		// Keep the search bounded even when unlimited radius is selected, to avoid huge world queries.
		double radius = unlimitedRadius ? 128.0 : settings.mergeRadius;
		if (radius <= 0.0) return;
		int maximum = Math.max(1, settings.maxMergedCount);
		List<ItemEntity> itemEntities = new ArrayList<>();
		for (var entity : level.getAllEntities()) {
			if (entity instanceof ItemEntity item && item.isAlive()) itemEntities.add(item);
		}
		for (ItemEntity target : itemEntities) {
			if (!target.isAlive()) continue;
			ItemStack targetStack = target.getItem();
			if (targetStack.isEmpty()) continue;
			AABB search = target.getBoundingBox().inflate(radius);
			List<ItemEntity> nearby = level.getEntitiesOfClass(ItemEntity.class, search,
				other -> other != target && other.isAlive() && other.getId() > target.getId());
			for (ItemEntity other : nearby) {
				if (!other.isAlive()) continue;
				if (target.getOwner() != other.getOwner()) continue;
				ItemStack otherStack = other.getItem();
				if (!ItemStack.isSameItemSameComponents(targetStack, otherStack)) continue;

				int available = maximum - targetStack.getCount();
				if (available <= 0) break;
				int moved = (int)Math.min((long)available, (long)otherStack.getCount());
				if (moved <= 0) continue;
				targetStack.grow(moved);
				otherStack.shrink(moved);
				target.setItem(targetStack);
				if (otherStack.isEmpty()) {
					other.discard();
				} else {
					other.setItem(otherStack);
					setCountLabel(other, otherStack.getCount());
				}
				setCountLabel(target, targetStack.getCount());
			}
		}
	}

	private static void setCountLabel(ItemEntity entity, int count) {
		entity.setCustomName(Component.literal(NumberParser.abbreviate(count)));
		entity.setCustomNameVisible(true);
	}
}
