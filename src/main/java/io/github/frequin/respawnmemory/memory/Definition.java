package io.github.frequin.respawnmemory.memory;

import java.util.List;

/**
 * The outcome of defining a Point: the new Memory and the Points that left it.
 *
 * @param memory    the Memory after the definition, the new Point at its head
 * @param replaced  Points removed because they were within the replacement radius of the new Point, most recent first
 *                  (a Point at the very same place is reused, not replaced)
 * @param forgotten Points dropped because the Memory was over its size, oldest first
 */
public record Definition(Memory memory, List<Point> replaced, List<Point> forgotten) {

	public Definition {
		replaced = List.copyOf(replaced);
		forgotten = List.copyOf(forgotten);
	}
}
