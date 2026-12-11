package io.github.frequin.respawnmemory.gametest;

import com.mojang.serialization.MapCodec;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;

/**
 * A hardcore world for the tests. The game test server is never hardcore on its own; tests declared in the
 * {@link #ENVIRONMENT} environment run in a batch of their own during which the server reports a hardcore world
 * ({@code GameTestServerHardcoreMixin}). The environment turns the flag on when its batch starts and off when it ends,
 * so it cannot leak into other tests, even when a hardcore test fails.
 */
public final class TestHardcore implements ModInitializer {

	/** Test environment of the hardcore tests ({@code data/respawn_memory-gametest/test_environment/hardcore.json}). */
	public static final String ENVIRONMENT = "respawn_memory-gametest:hardcore";

	private static volatile boolean on;

	public static boolean isOn() {
		return on;
	}

	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.TEST_ENVIRONMENT_DEFINITION_TYPE, Identifier.parse(ENVIRONMENT), Environment.CODEC);
	}

	/** The environment type: hardcore while its batch runs. */
	public record Environment() implements TestEnvironmentDefinition<Unit> {

		static final MapCodec<Environment> CODEC = MapCodec.unit(new Environment());

		@Override
		public Unit setup(ServerLevel level) {
			on = true;
			return Unit.INSTANCE;
		}

		@Override
		public void teardown(ServerLevel level, Unit saveData) {
			on = false;
		}

		@Override
		public MapCodec<Environment> codec() {
			return CODEC;
		}
	}
}
