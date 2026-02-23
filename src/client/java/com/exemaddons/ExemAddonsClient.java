package com.exemaddons;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;


public class ExemAddonsClient implements ClientModInitializer {

	private boolean shouldOpenMenu = false;

	@Override
	public void onInitializeClient() {


		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			dispatcher.register(ClientCommandManager.literal("exemaddons").executes(context -> {

				shouldOpenMenu = true;
				return 1;
			}));
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (shouldOpenMenu) {
				shouldOpenMenu = false;
				client.setScreen(new MainMenuScreen());
			}
		});
	}
}