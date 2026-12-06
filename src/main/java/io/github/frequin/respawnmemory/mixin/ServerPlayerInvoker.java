package io.github.frequin.respawnmemory.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Vanilla's respawn validation, callable on any respawn config without touching the player's own. */
@Mixin(ServerPlayer.class)
public interface ServerPlayerInvoker {

	/**
	 * Vanilla's {@code findRespawnAndUseSpawnBlock}: present when vanilla would respawn the player there. With
	 * {@code consumeSpawnBlock = false} it changes nothing in the world (it may load the chunk).
	 */
	@Invoker("findRespawnAndUseSpawnBlock")
	static Optional<?> respawnMemory$findRespawn(ServerLevel level, ServerPlayer.RespawnConfig config, boolean consumeSpawnBlock) {
		throw new AssertionError();
	}
}
