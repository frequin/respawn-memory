package io.github.frequin.respawnmemory.memory;

/**
 * The balancing values the creation rules depend on.
 *
 * @param memorySize    how many Points the Memory keeps (gamerule {@code respawn_memory:memory_size})
 * @param replaceRadius replacement radius in blocks, horizontal distance (gamerule {@code respawn_memory:replace_radius})
 */
public record Rules(int memorySize, int replaceRadius) {

	public static final int MIN_MEMORY_SIZE = 1;
	public static final int MAX_MEMORY_SIZE = 9;
	public static final int MIN_REPLACE_RADIUS = 0;
	public static final int MAX_REPLACE_RADIUS = 4096;

	/** The mod's defaults (spec section 4). */
	public static final Rules DEFAULT = new Rules(3, 256);

	/** The rules for these values, each brought back to its nearest bound when out of bounds (spec section 4). */
	public static Rules clamped(int memorySize, int replaceRadius) {
		return new Rules(clampMemorySize(memorySize), clampReplaceRadius(replaceRadius));
	}

	public static int clampMemorySize(int memorySize) {
		return Math.clamp(memorySize, MIN_MEMORY_SIZE, MAX_MEMORY_SIZE);
	}

	public static int clampReplaceRadius(int replaceRadius) {
		return Math.clamp(replaceRadius, MIN_REPLACE_RADIUS, MAX_REPLACE_RADIUS);
	}
}
