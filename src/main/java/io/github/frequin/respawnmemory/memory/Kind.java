package io.github.frequin.respawnmemory.memory;

import java.util.Locale;
import java.util.Optional;

/** The sort of a {@link Point}, fixed when it is created from the block at its position. */
public enum Kind {
	/** A bed ({@code #minecraft:beds}). */
	BED,
	/** A respawn anchor. */
	ANCHOR,
	/** Anything else: a point set by {@code /spawnpoint} where there is no bed or anchor. */
	COMMAND;

	/** The lowercase name ({@code bed}, {@code anchor}, {@code command}), used in saves and translation keys. */
	public String id() {
		return name().toLowerCase(Locale.ROOT);
	}

	/** The kind whose {@link #id()} is {@code id}, if any. */
	public static Optional<Kind> byId(String id) {
		for (Kind kind : values()) {
			if (kind.id().equals(id)) {
				return Optional.of(kind);
			}
		}
		return Optional.empty();
	}
}
