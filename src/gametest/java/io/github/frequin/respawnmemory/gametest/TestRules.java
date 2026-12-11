package io.github.frequin.respawnmemory.gametest;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.server.level.ServerPlayer;

import io.github.frequin.respawnmemory.memory.Rules;

/**
 * Rules forced for one player, read by {@code PointDefinitionsRulesMixin} instead of the server's gamerules. Lets tests
 * that put several beds a few blocks apart keep them all (radius 0) without touching the server-wide gamerules. Each
 * test has its own players, so an override cannot reach another test, even one running in the same tick;
 * {@link TestPlayers#leave} drops it.
 */
public final class TestRules {

	/** No replacement: neighbouring Points are all kept, only the very same place is reused. */
	public static final Rules NO_REPLACEMENT = new Rules(Rules.DEFAULT.memorySize(), 0);

	private static final Map<UUID, Rules> BY_PLAYER = new ConcurrentHashMap<>();

	private TestRules() {
	}

	public static void use(ServerPlayer player, Rules forced) {
		BY_PLAYER.put(player.getUUID(), forced);
	}

	public static void clear(ServerPlayer player) {
		BY_PLAYER.remove(player.getUUID());
	}

	/** The rules forced for {@code player}, or {@code null} to use the server's. */
	public static Rules current(ServerPlayer player) {
		return BY_PLAYER.get(player.getUUID());
	}
}
