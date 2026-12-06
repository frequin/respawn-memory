package io.github.frequin.respawnmemory;

import java.util.Locale;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import io.github.frequin.respawnmemory.memory.Choice;
import io.github.frequin.respawnmemory.memory.Kind;
import io.github.frequin.respawnmemory.memory.Point;

/** The mod's player-facing texts (spec section 5). Every text goes through a {@code respawn_memory.} key. */
public final class Messages {

	public static final String MEMORIZED = "respawn_memory.point.memorized";
	public static final String FORGOTTEN = "respawn_memory.point.forgotten";
	/** One key per kind ({@code .bed}, {@code .anchor}, {@code .command}): French needs the article (« le lit », « l'ancre »). */
	public static final String REPLACED_PREFIX = "respawn_memory.point.replaced.";
	public static final String SKIPPED_PREFIX = "respawn_memory.skipped.";
	public static final String KIND_PREFIX = "respawn_memory.kind.";
	public static final String DIMENSION_PREFIX = "respawn_memory.dimension";

	private Messages() {
	}

	/** « Point de réapparition mémorisé (2/3) »: Points after the addition / size of the Memory. */
	public static Component memorized(int count, int size) {
		return Component.translatable(MEMORIZED, count, size);
	}

	/** « Point oublié : lit à x y z (Overworld) ». */
	public static Component forgotten(Point point) {
		return Component.translatable(FORGOTTEN,
			kind(point.kind()), point.x(), point.y(), point.z(), dimension(point.dimension()));
	}

	/** « Point de réapparition déplacé (remplace le lit à x, z) ». */
	public static Component replaced(Point point) {
		return Component.translatable(REPLACED_PREFIX + point.kind().id(), point.x(), point.z());
	}

	/** « Lit à x y z obstrué : réapparition au point suivant », and the like for each kind and reason. */
	public static Component skipped(Choice.Skip skip) {
		Point point = skip.point();
		String key = SKIPPED_PREFIX + point.kind().id() + "." + skip.reason().name().toLowerCase(Locale.ROOT);
		return Component.translatable(key, point.x(), point.y(), point.z());
	}

	/** The label of a kind: « lit », « ancre », « point fixé par commande ». */
	public static Component kind(Kind kind) {
		return Component.translatable(KIND_PREFIX + kind.id());
	}

	/** A dimension's translated name, or its identifier for a dimension the mod does not know (modded). */
	public static Component dimension(String dimension) {
		Identifier id = Identifier.parse(dimension);
		return Component.translatableWithFallback(id.toLanguageKey(DIMENSION_PREFIX), id.toString());
	}
}
