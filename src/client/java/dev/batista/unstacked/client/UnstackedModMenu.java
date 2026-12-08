package dev.batista.unstacked.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Mod Menu integration that deliberately provides no settings screen. */
public final class UnstackedModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		// Configuration is managed by the server through /unstacked chat commands.
		return parent -> null;
	}
}
