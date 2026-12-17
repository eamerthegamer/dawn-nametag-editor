package com.dawnnametag;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DawnNametagMod implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("dawnnametag");

	@Override
	public void onInitializeClient() {
		Config.load();
		ClientTickEvents.END_CLIENT_TICK.register(IconRenderer::tick);
	}
}
