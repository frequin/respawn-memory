package io.github.frequin.respawnmemory;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.server.level.ServerPlayer;

import io.github.frequin.respawnmemory.memory.Memory;

/**
 * Import at first load (spec sections 2 and 6): a player who joins without a Memory (new player, or mod added to an
 * existing world) gets their vanilla respawn point, if any, as the first Point, silently. The kind comes from the
 * block at the position. A player without a vanilla point gets an empty Memory, so the import happens only once.
 */
public final class VanillaImport {

	private VanillaImport() {
	}

	static void register() {
		ServerPlayerEvents.JOIN.register(VanillaImport::onJoin);
	}

	static void onJoin(ServerPlayer player) {
		if (!RespawnMemory.isActive(player.level().getServer()) || player.hasAttached(PlayerMemory.ATTACHMENT)) {
			return;
		}
		ServerPlayer.RespawnConfig config = player.getRespawnConfig();
		Memory memory = Memory.EMPTY;
		if (config != null) {
			memory = memory.define(
				Points.fromRespawnConfig(config, Points.kindAt(player.level().getServer(), config)),
				PointDefinitions.rules(player)).memory();
		}
		PlayerMemory.set(player, memory);
	}
}
