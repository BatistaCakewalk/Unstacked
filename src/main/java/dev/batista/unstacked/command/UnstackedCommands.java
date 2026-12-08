package dev.batista.unstacked.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.batista.unstacked.Unstacked;
import dev.batista.unstacked.config.UnstackedConfig;
import dev.batista.unstacked.util.NumberParser;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;

public final class UnstackedCommands {
	private UnstackedCommands() {
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("unstacked")
			.requires(UnstackedCommands::canUse)
			.then(Commands.literal("get").executes(context -> get(context.getSource())))
			.then(Commands.literal("set")
				.then(Commands.argument("first", StringArgumentType.word())
					.executes(context -> setDefault(context.getSource(), StringArgumentType.getString(context, "first")))
					.then(Commands.argument("value", StringArgumentType.word())
						.executes(context -> setItem(context.getSource(),
							StringArgumentType.getString(context, "first"),
							StringArgumentType.getString(context, "value"))))))
			.then(Commands.literal("unlimited").executes(context -> unlimited(context.getSource())))
			.then(Commands.literal("reset").executes(context -> reset(context.getSource())))
			.then(Commands.literal("merge")
				.then(Commands.literal("radius")
					.then(Commands.argument("value", StringArgumentType.word())
						.executes(context -> setRadius(context.getSource(), StringArgumentType.getString(context, "value")))))
				.then(Commands.literal("max")
					.then(Commands.argument("value", StringArgumentType.word())
						.executes(context -> setMergeMax(context.getSource(), StringArgumentType.getString(context, "value")))))));
	}

	private static boolean canUse(CommandSourceStack source) {
		MinecraftServer server = source.getServer();
		// Minecraft 26.2 checks command visibility using a server-less source during login.
		// That temporary source must be allowed through; execution still uses the real source.
		return server == null || server.isSingleplayer()
			|| source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
	}

	private static int get(CommandSourceStack source) {
		UnstackedConfig.Settings settings = UnstackedConfig.get();
		return reply(source, "Default limit: " + NumberParser.formatLimit(settings.defaultLimit)
			+ "; unlimited: " + settings.unlimited
			+ "; item overrides: " + settings.itemOverrides.size()
			+ "; merge radius: " + (settings.mergeRadius < 0 ? "unlimited" : settings.mergeRadius)
			+ "; merge max: " + settings.maxMergedCount);
	}

	private static int setDefault(CommandSourceStack source, String raw) {
		try {
			int value = NumberParser.parse(raw);
			UnstackedConfig.Settings settings = UnstackedConfig.get();
			settings.unlimited = value == NumberParser.UNLIMITED;
			if (!settings.unlimited) settings.defaultLimit = value;
			Unstacked.saveAndSync(source.getServer());
			return reply(source, "Default stack limit set to " + (settings.unlimited ? "unlimited" : value));
		} catch (IllegalArgumentException exception) {
			return error(source, exception.getMessage());
		}
	}

	private static int setItem(CommandSourceStack source, String rawItem, String rawValue) {
		try {
			int value = NumberParser.parse(rawValue);
			Identifier id = Identifier.tryParse(rawItem);
			if (id == null) return error(source, "Invalid item id '" + rawItem + "'. Use a name such as minecraft:stone.");
			Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(null);
			if (item == null) return error(source, "Unknown item '" + id + "'.");
			UnstackedConfig.get().itemOverrides.put(id.toString(), value);
			Unstacked.saveAndSync(source.getServer());
			return reply(source, "Stack limit for " + id + " set to " + NumberParser.formatLimit(value));
		} catch (IllegalArgumentException exception) {
			return error(source, exception.getMessage());
		}
	}

	private static int unlimited(CommandSourceStack source) {
		UnstackedConfig.get().unlimited = true;
		Unstacked.saveAndSync(source.getServer());
		return reply(source, "Global stack limit set to unlimited.");
	}

	private static int reset(CommandSourceStack source) {
		UnstackedConfig.reset();
		Unstacked.saveAndSync(source.getServer());
		return reply(source, "Unstacked settings reset to defaults.");
	}

	private static int setRadius(CommandSourceStack source, String raw) {
		try {
			double value = NumberParser.parseDecimal(raw);
			UnstackedConfig.get().mergeRadius = value;
			Unstacked.saveAndSync(source.getServer());
			return reply(source, "Merge radius set to " + (value == NumberParser.UNLIMITED_RADIUS ? "unlimited" : value) + ".");
		} catch (IllegalArgumentException exception) {
			return error(source, exception.getMessage());
		}
	}

	private static int setMergeMax(CommandSourceStack source, String raw) {
		try {
			int value = NumberParser.parse(raw);
			if (value == NumberParser.UNLIMITED) value = Integer.MAX_VALUE;
			UnstackedConfig.get().maxMergedCount = value;
			Unstacked.saveAndSync(source.getServer());
			return reply(source, "Maximum merged item count set to " + value + ".");
		} catch (IllegalArgumentException exception) {
			return error(source, exception.getMessage());
		}
	}

	private static int reply(CommandSourceStack source, String message) {
		source.sendSuccess(() -> Component.literal(message), false);
		return 1;
	}

	private static int error(CommandSourceStack source, String message) {
		source.sendFailure(Component.literal(message));
		return 0;
	}
}
