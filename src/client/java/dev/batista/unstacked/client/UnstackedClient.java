package dev.batista.unstacked.client;

import net.fabricmc.api.ClientModInitializer;
import dev.batista.unstacked.config.UnstackedConfig;
import dev.batista.unstacked.network.ConfigSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class UnstackedClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ConfigSyncPayload.TYPE, (payload, context) ->
            context.client().execute(() -> UnstackedConfig.applyJson(payload.json())));
    }
}
