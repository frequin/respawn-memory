package io.github.frequin.respawnmemory.memory;

import java.util.List;

/**
 * The outcome of defining a Point: the new Memory and the Points that left it.
 *
 * @param memory    the Memory after the definition, the new Point at its head
 * @param forgotten Points dropped because the Memory was over its size, oldest first
 */
public record Definition(Memory memory, List<Point> forgotten) {

	public Definition {
		forgotten = List.copyOf(forgotten);
	}
}
