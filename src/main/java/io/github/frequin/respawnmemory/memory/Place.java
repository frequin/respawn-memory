package io.github.frequin.respawnmemory.memory;

/**
 * Where a {@link Point} is: a dimension (its identifier, e.g. {@code minecraft:overworld}) and a block position.
 * Two Points are at the same place when dimension and block are equal (orientation is not part of the place).
 */
public record Place(String dimension, int x, int y, int z) {

	/**
	 * Whether {@code other} is in the same dimension and strictly closer than {@code radius} blocks, horizontally
	 * (Euclidean distance on x and z, height ignored, no Nether/Overworld scaling).
	 */
	public boolean isWithin(int radius, Place other) {
		long dx = (long) x - other.x;
		long dz = (long) z - other.z;
		return dimension.equals(other.dimension) && dx * dx + dz * dz < (long) radius * radius;
	}
}
