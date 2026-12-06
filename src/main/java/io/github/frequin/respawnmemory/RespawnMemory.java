package io.github.frequin.respawnmemory;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.fabricmc.api.ModInitializer;
import net.minecraft.server.MinecraftServer;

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

	/**
	 * Whether the mod acts on this server. In a hardcore world (the world's own flag) it does nothing: every hook
	 * leaves vanilla alone (spec sections 2 and 6).
	 */
	public static boolean isActive(MinecraftServer server) {
		return !server.isHardcore();
	}

}
