package io.github.frequin.respawnmemory.memory;

/**
 * A remembered respawn place: its {@link Place}, its {@link Kind}, the orientation to respawn with, and vanilla's
 * {@code forced} flag (set by {@code /spawnpoint}), kept so the Point can be turned back into a vanilla respawn config.
 */
public record Point(Place place, Kind kind, float yaw, float pitch, boolean forced) {

	/** The identifier of the Point's dimension, e.g. {@code minecraft:overworld}. */
	public String dimension() {
		return place.dimension();
	}

	public int x() {
		return place.x();
	}

	public int y() {
		return place.y();
	}

	public int z() {
		return place.z();
	}
}
