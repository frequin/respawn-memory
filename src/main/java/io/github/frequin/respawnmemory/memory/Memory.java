package io.github.frequin.respawnmemory.memory;

import java.util.ArrayList;
import java.util.List;

/**
 * A player's Respawn Memory: the Points, most recent first. Immutable; every change returns a new Memory.
 * Pure Java on purpose (no Minecraft types), so the creation rules are unit-testable.
 */
public record Memory(List<Point> points) {

	public static final Memory EMPTY = new Memory(List.of());

	public Memory {
		points = List.copyOf(points);
	}

	/** Applies the creation rules (spec section 2) for a newly defined Point. */
	public Definition define(Point point, Rules rules) {
		List<Point> next = new ArrayList<>();
		List<Point> replaced = new ArrayList<>();
		next.add(point);
		for (Point remembered : points) {
			if (remembered.place().equals(point.place())) {
				continue;
			}
			if (remembered.place().isWithin(rules.replaceRadius(), point.place())) {
				replaced.add(remembered);
			} else {
				next.add(remembered);
			}
		}
		List<Point> forgotten = new ArrayList<>();
		while (next.size() > rules.memorySize()) {
			forgotten.add(next.removeLast());
		}
		return new Definition(new Memory(next), replaced, forgotten);
	}
}
