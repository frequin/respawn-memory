package io.github.frequin.respawnmemory;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.fabricmc.api.ModInitializer;

import io.github.frequin.respawnmemory.network.ClientRequirement;

public class RespawnMemory implements ModInitializer {

	public static final String MOD_ID = "respawn_memory";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		RespawnMemoryGameRules.register();
		PlayerMemory.register();
		ClientRequirement.register();
		VanillaImport.register();
		LOGGER.info("Respawn Memory loaded");
	}

}
