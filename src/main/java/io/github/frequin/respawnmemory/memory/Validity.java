package io.github.frequin.respawnmemory.memory;

/** What vanilla's validation says of a {@link Point} at respawn time, with the reason when it refuses it. */
public enum Validity {
	/** Vanilla accepts to respawn the player there. */
	VALID,
	/** The block is there but the place around it is not free. The Point is kept. */
	OBSTRUCTED,
	/** An anchor without charge. The Point is kept. */
	EMPTY,
	/** The bed or anchor is no longer there, or the dimension no longer exists. The Point is removed. */
	GONE
}
