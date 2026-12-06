package io.github.frequin.respawnmemory.memory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * The choice of a Point at respawn (spec section 2): the most recent valid Point, the Points skipped before it, and
 * the Memory without the skipped Points whose block is gone. The choice never reorders the Memory.
 *
 * @param chosen  the Point to respawn at, empty when no Point is valid (vanilla then uses the world spawn)
 * @param memory  the Memory after the choice
 * @param skipped the Points tested and refused, most recent first
 */
public record Choice(Optional<Point> chosen, Memory memory, List<Skip> skipped) {

	/** A Point refused at respawn, and why. */
	public record Skip(Point point, Validity reason) {
	}

	public Choice {
		skipped = List.copyOf(skipped);
	}

	/** Tests the Points most recent first with {@code validity}, stopping at the first valid one. */
	public static Choice of(Memory memory, Function<Point, Validity> validity) {
		List<Point> kept = new ArrayList<>();
		List<Skip> skipped = new ArrayList<>();
		Point chosen = null;
		for (Point point : memory.points()) {
			if (chosen != null) {
				kept.add(point);
				continue;
			}
			Validity result = validity.apply(point);
			if (result == Validity.VALID) {
				chosen = point;
			} else {
				skipped.add(new Skip(point, result));
			}
			if (result != Validity.GONE) {
				kept.add(point);
			}
		}
		return new Choice(Optional.ofNullable(chosen), new Memory(kept), skipped);
	}
}
