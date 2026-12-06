package io.github.frequin.respawnmemory.gametest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/** System messages sent to each player during the tests, recorded by {@code ServerPlayerMessagesMixin}. */
public final class SentMessages {

	/** A message as the player received it. {@code key} is the translation key, or the literal text. */
	public record Sent(String key, List<Object> args, boolean overlay) {
	}

	/**
	 * Stands for vanilla's "You have no home bed or charged respawn anchor..." message, which the client writes when it
	 * receives the {@code NO_RESPAWN_BLOCK_AVAILABLE} game event; recorded in sending order with the other messages.
	 */
	public static final String NO_RESPAWN_BLOCK = "block.minecraft.spawn.not_valid";

	private static final Map<UUID, List<Sent>> BY_PLAYER = new ConcurrentHashMap<>();

	private SentMessages() {
	}

	public static void record(UUID player, Component message, boolean overlay) {
		Sent sent;
		if (message.getContents() instanceof TranslatableContents translatable) {
			sent = new Sent(translatable.getKey(), List.of(translatable.getArgs()), overlay);
		} else {
			sent = new Sent(message.getString(), List.of(), overlay);
		}
		BY_PLAYER.computeIfAbsent(player, p -> new ArrayList<>()).add(sent);
	}

	public static List<Sent> to(UUID player) {
		return List.copyOf(BY_PLAYER.getOrDefault(player, List.of()));
	}
}
