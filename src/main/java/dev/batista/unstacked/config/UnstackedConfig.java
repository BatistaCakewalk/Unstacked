package dev.batista.unstacked.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Server-owned settings shared with clients for display and predictions. */
public final class UnstackedConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("unstacked.json");
	private static volatile Settings current = new Settings();

	private UnstackedConfig() {
	}

	public static Settings get() {
		return current;
	}

	public static void reset() {
		current = new Settings();
	}

	public static void load() {
		if (!Files.exists(FILE)) {
			current = new Settings();
			save();
			return;
		}
		try {
			Settings loaded = GSON.fromJson(Files.readString(FILE), Settings.class);
			current = loaded == null ? new Settings() : loaded.withDefaults();
		} catch (IOException | RuntimeException exception) {
			throw new IllegalStateException("Could not load " + FILE, exception);
		}
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(current));
		} catch (IOException exception) {
			throw new IllegalStateException("Could not save " + FILE, exception);
		}
	}

	public static String toJson() {
		return GSON.toJson(current);
	}

	public static void applyJson(String json) {
		Settings received = GSON.fromJson(json, Settings.class);
		current = received == null ? new Settings() : received.withDefaults();
	}

	public static int limitFor(Item item) {
		Settings settings = current;
		if (settings.unlimited) {
			return Integer.MAX_VALUE;
		}
		String id = BuiltInRegistries.ITEM.getKey(item).toString();
		int limit = settings.itemOverrides.getOrDefault(id, settings.defaultLimit);
		return limit < 0 ? Integer.MAX_VALUE : limit;
	}

	public static int stackLimitFor(Item item, int vanillaLimit) {
		Settings settings = current;
		String id = BuiltInRegistries.ITEM.getKey(item).toString();
		Integer override = settings.itemOverrides.get(id);
		if (override != null) return override < 0 ? Integer.MAX_VALUE : override;
		if (settings.unlimited) return Integer.MAX_VALUE;
		if (settings.defaultLimit < 0) return Integer.MAX_VALUE;
		// 26.2's item prototype limit is 99, while older versions used 64.
		// Apply the global default to every stackable item and retain the one-item
		// limit for tools and other items that are not stackable by default.
		return vanillaLimit > 1 ? settings.defaultLimit : vanillaLimit;
	}

	public static final class Settings {
		public int defaultLimit = 999;
		public Map<String, Integer> itemOverrides = new LinkedHashMap<>();
		public boolean unlimited;
		public double mergeRadius = 2.5;
		public int maxMergedCount = Integer.MAX_VALUE;

		private Settings withDefaults() {
			if (itemOverrides == null) itemOverrides = new LinkedHashMap<>();
			if (defaultLimit < 1 && defaultLimit != -1) defaultLimit = 999;
			if (!Double.isFinite(mergeRadius) || (mergeRadius < 0 && mergeRadius != -1.0)) mergeRadius = 2.5;
			if (maxMergedCount < 1) maxMergedCount = Integer.MAX_VALUE;
			return this;
		}
	}
}
