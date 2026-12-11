package io.github.frequin.respawnmemory;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelData;

import io.github.frequin.respawnmemory.memory.Choice;
import io.github.frequin.respawnmemory.memory.Kind;
import io.github.frequin.respawnmemory.memory.Memory;
import io.github.frequin.respawnmemory.memory.Point;
import io.github.frequin.respawnmemory.memory.Validity;
import io.github.frequin.respawnmemory.mixin.ServerPlayerInvoker;

/**
 * The choice of the Point at respawn (see docs/adr/0002-respawn-delegated-to-vanilla.md): runs just before vanilla
 * resolves the player's respawn point, puts the most recent valid Point in vanilla's config and lets vanilla respawn
 * the player there (consuming an anchor charge by its own rules).
 */
public final class RespawnChoices {

	private RespawnChoices() {
	}

	/**
	 * Chooses the Point for {@code player}, about to respawn. Skipped Points are announced right away, so their messages
	 * come before vanilla's "no respawn block" message when no Point is valid. An empty Memory, or a hardcore world,
	 * leaves vanilla alone.
	 */
	public static void choose(ServerPlayer player) {
		MinecraftServer server = player.level().getServer();
		if (!RespawnMemory.isActive(server)) {
			return;
		}
		Memory memory = PlayerMemory.get(player);
		if (memory.points().isEmpty()) {
			return;
		}
		Choice choice = Choice.of(memory, point -> validity(server, point));
		if (!choice.memory().equals(memory)) {
			PlayerMemory.set(player, choice.memory());
		}
		for (Choice.Skip skip : choice.skipped()) {
			player.sendSystemMessage(Messages.skipped(skip));
		}
		ServerPlayer.RespawnConfig config = choice.chosen().map(Points::toRespawnConfig).orElseGet(() -> failing(server, choice.memory()));
		player.setRespawnPosition(config, false);
	}

	/**
	 * A config vanilla refuses with its "no respawn block" message, then uses the world spawn: the most recent Point left
	 * in the Memory (its dimension exists, so vanilla tests it and refuses it), or, when every Point was removed, a
	 * non-forced point under the Overworld (no bed or anchor there). Vanilla says nothing for a missing dimension or a
	 * null config, so the removed Points themselves will not do.
	 */
	private static ServerPlayer.RespawnConfig failing(MinecraftServer server, Memory left) {
		if (!left.points().isEmpty()) {
			return Points.toRespawnConfig(left.points().getFirst());
		}
		ServerLevel overworld = server.overworld();
		BlockPos belowTheWorld = new BlockPos(0, overworld.getMinY() - 1, 0);
		return new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(overworld.dimension(), belowTheWorld, 0F, 0F), false);
	}

	/**
	 * Vanilla's verdict on {@code point}, without side effect, with the reason when it refuses: the dimension or the bed
	 * or anchor of the Point is gone (removed), an anchor is empty, or the place is obstructed (kept).
	 * <p>
	 * A command Point that is not forced is gone too: {@code /spawnpoint} always forces, so it can only be a vanilla point
	 * imported after its bed or anchor vanished (see {@link VanillaImport}), which vanilla will never accept again.
	 */
	static Validity validity(MinecraftServer server, Point point) {
		ServerLevel level = server.getLevel(Points.dimension(point));
		if (level == null) {
			return Validity.GONE;
		}
		BlockState state = level.getBlockState(Points.blockPos(point));
		boolean gone = point.kind() == Kind.COMMAND ? !point.forced() : Points.kindOf(state) != point.kind();
		if (gone) {
			return Validity.GONE;
		}
		if (ServerPlayerInvoker.respawnMemory$findRespawn(level, Points.toRespawnConfig(point), false).isPresent()) {
			return Validity.VALID;
		}
		if (point.kind() == Kind.ANCHOR && !point.forced() && state.getValue(RespawnAnchorBlock.CHARGE) == 0) {
			return Validity.EMPTY;
		}
		return Validity.OBSTRUCTED;
	}
}
