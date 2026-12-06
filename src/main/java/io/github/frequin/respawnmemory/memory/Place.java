package io.github.frequin.respawnmemory.memory;

/**
 * Where a {@link Point} is: a dimension (its identifier, e.g. {@code minecraft:overworld}) and a block position.
 * Two Points are at the same place when dimension and block are equal (orientation is not part of the place).
 */
public record Place(String dimension, int x, int y, int z) {
}
