package io.github.frequin.respawnmemory.memory;

/**
 * The balancing values the creation rules depend on.
 *
 * @param memorySize    how many Points the Memory keeps (gamerule {@code respawn_memory:memory_size})
 * @param replaceRadius replacement radius in blocks, horizontal distance (gamerule {@code respawn_memory:replace_radius})
 */
public record Rules(int memorySize, int replaceRadius) {

	/** The mod's defaults (spec section 4). */
	public static final Rules DEFAULT = new Rules(3, 256);
}
