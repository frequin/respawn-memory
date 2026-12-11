package io.github.frequin.respawnmemory;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;

import io.github.frequin.respawnmemory.network.ClientRequirement;

public class RespawnMemoryClient implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// Registering the receiver advertises the handshake channel, which the server requires.
		ClientConfigurationNetworking.registerGlobalReceiver(ClientRequirement.Handshake.TYPE, (payload, context) -> {
		});
	}

}
