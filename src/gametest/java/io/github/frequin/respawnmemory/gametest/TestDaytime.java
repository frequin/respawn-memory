package io.github.frequin.respawnmemory.gametest;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.level.gamerules.GameRules;

/**
 * Fixed noon for the tests. Clicking a bed by day sets the respawn point without sleeping, which the bed tests rely on:
 * at night the player falls asleep in the first bed and the next clicks do nothing. The game test world is kept between
 * runs ({@code build/run/gameTest/world}), so its clock would otherwise reach night after a few runs: the time is set to
 * noon and stopped each time the server starts.
 */
public final class TestDaytime implements ModInitializer {

	private static final int NOON = 6000;

	@Override
	public void onInitialize() {
		ServerLifecycleEvents.SERVER_STARTED.register(TestDaytime::fixNoon);
	}

	private static void fixNoon(MinecraftServer server) {
		server.getGameRules().set(GameRules.ADVANCE_TIME, false, server);
		server.clockManager().setTotalTicks(server.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD), NOON);
	}
}
