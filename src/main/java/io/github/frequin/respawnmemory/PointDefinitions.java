package io.github.frequin.respawnmemory;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import io.github.frequin.respawnmemory.memory.Definition;
import io.github.frequin.respawnmemory.memory.Point;
import io.github.frequin.respawnmemory.memory.Rules;

/**
 * Entry point of the mixins when vanilla defines a respawn point from one of the three sources (bed, anchor,
 * {@code /spawnpoint}): applies the creation rules to the player's Memory and tells the player.
 */
public final class PointDefinitions {

	private PointDefinitions() {
	}

	/**
	 * Called just before vanilla stores {@code config} as the player's respawn point (or, for an anchor already set,
	 * instead of vanilla's silent no-op), with the {@code showMessage} vanilla was about to use. Returns the
	 * {@code showMessage} to give vanilla: {@code false}, since our message replaces vanilla's "Respawn point set".
	 * <p>
	 * In a hardcore world it does nothing and leaves {@code showMessage} as it was (vanilla alone). A {@code null} config
	 * (vanilla reset) leaves the Memory alone.
	 */
	public static boolean define(ServerPlayer player, ServerPlayer.RespawnConfig config, boolean showMessage) {
		MinecraftServer server = player.level().getServer();
		if (!RespawnMemory.isActive(server)) {
			return showMessage;
		}
		if (config != null) {
			define(player, server, config);
		}
		return false;
	}

	private static void define(ServerPlayer player, MinecraftServer server, ServerPlayer.RespawnConfig config) {
		Rules rules = rules(player);
		Point point = Points.fromRespawnConfig(config, Points.kindAt(server, config));
		Definition definition = PlayerMemory.get(player).define(point, rules);
		PlayerMemory.set(player, definition.memory());

		player.sendOverlayMessage(Messages.memorized(definition.memory().points().size(), rules.memorySize()));
		for (Point replaced : definition.replaced()) {
			player.sendSystemMessage(Messages.replaced(replaced));
		}
		for (Point forgotten : definition.forgotten()) {
			player.sendSystemMessage(Messages.forgotten(forgotten));
		}
	}

	/**
	 * The creation rules for {@code player}'s Points: the server's gamerules (see {@link RespawnMemoryGameRules#rules}).
	 * <p>
	 * Also the seam of the game tests: {@code PointDefinitionsRulesMixin} (src/gametest) replaces the result to force
	 * rules for one player without touching the server-wide gamerules. Keep every read of the rules going through here.
	 */
	public static Rules rules(ServerPlayer player) {
		return RespawnMemoryGameRules.rules(player.level().getServer());
	}
}
