package io.github.frequin.respawnmemory;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import io.github.frequin.respawnmemory.memory.Kind;
import io.github.frequin.respawnmemory.memory.Memory;
import io.github.frequin.respawnmemory.memory.Point;

/**
 * Where each player's Respawn Memory lives: a persistent player attachment, copied on death, never synced to clients.
 * A player without the attachment has no Memory yet: {@link VanillaImport} creates it when they join.
 */
public final class PlayerMemory {

	private static final Codec<Kind> KIND_CODEC = Codec.STRING.comapFlatMap(
		id -> Kind.byId(id).map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Unknown respawn point kind: " + id)),
		Kind::id);

	/** A Point, stored as vanilla stores a respawn config, plus its kind. */
	private static final Codec<Point> POINT_CODEC = RecordCodecBuilder.create(i -> i.group(
		ServerPlayer.RespawnConfig.CODEC.fieldOf("respawn").forGetter(Points::toRespawnConfig),
		KIND_CODEC.fieldOf("kind").forGetter(Point::kind)
	).apply(i, Points::fromRespawnConfig));

	public static final Codec<Memory> CODEC = POINT_CODEC.listOf().xmap(Memory::new, Memory::points);

	public static final AttachmentType<Memory> ATTACHMENT = AttachmentRegistry.create(
		Identifier.fromNamespaceAndPath(RespawnMemory.MOD_ID, "memory"),
		builder -> builder.persistent(CODEC).copyOnDeath());

	private PlayerMemory() {
	}

	/** Forces the attachment registration (called from the mod initializer). */
	static void register() {
	}

	/** The player's Memory, empty if they have none yet. */
	public static Memory get(ServerPlayer player) {
		return player.getAttachedOrElse(ATTACHMENT, Memory.EMPTY);
	}

	public static void set(ServerPlayer player, Memory memory) {
		player.setAttached(ATTACHMENT, memory);
	}
}
