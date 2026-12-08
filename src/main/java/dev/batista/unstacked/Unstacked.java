package dev.batista.unstacked;

import dev.batista.unstacked.command.UnstackedCommands;
import dev.batista.unstacked.config.UnstackedConfig;
import dev.batista.unstacked.network.ConfigSyncPayload;
import dev.batista.unstacked.entity.ItemEntityMerger;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class Unstacked implements ModInitializer {
	public static final String MOD_ID = "unstacked";

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(ConfigSyncPayload.TYPE, ConfigSyncPayload.CODEC);
		ItemEntityMerger.register();
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			UnstackedCommands.register(dispatcher));
		ServerLifecycleEvents.SERVER_STARTED.register(server -> UnstackedConfig.load());
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sendConfig(handler.player));
	}

	public static void saveAndSync(MinecraftServer server) {
		UnstackedConfig.save();
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			sendConfig(player);
		}
	}

	private static void sendConfig(ServerPlayer player) {
		ServerPlayNetworking.send(player, new ConfigSyncPayload(UnstackedConfig.toJson()));
	}
}
