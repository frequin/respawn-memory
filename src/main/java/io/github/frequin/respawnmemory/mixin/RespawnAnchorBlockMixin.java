package io.github.frequin.respawnmemory.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.RespawnAnchorBlock;

import io.github.frequin.respawnmemory.PointDefinitions;

/**
 * Anchor source. Vanilla sets the point only when the anchor differs from the player's current vanilla point; on the
 * same anchor it returns silently. That vanilla point is not always the head of the Memory (after a respawn on an older
 * Point, or a failed respawn), so the silent branch is treated as a definition too: the Point goes back to the head and
 * the player is told, without vanilla's sound (nothing changes for vanilla).
 */
@Mixin(RespawnAnchorBlock.class)
public abstract class RespawnAnchorBlockMixin {

	@WrapOperation(
		method = "useWithoutItem",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setRespawnPosition(Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;Z)V"))
	private void respawnMemory$defineAnchorPoint(ServerPlayer player, ServerPlayer.RespawnConfig config, boolean showMessage, Operation<Void> original) {
		original.call(player, config, PointDefinitions.define(player, config, showMessage));
	}

	@WrapOperation(
		method = "useWithoutItem",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;isSamePosition(Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;)Z"))
	private boolean respawnMemory$redefineSameAnchor(ServerPlayer.RespawnConfig current, ServerPlayer.RespawnConfig anchor, Operation<Boolean> original,
		@Local(argsOnly = true) Player player) {
		boolean same = original.call(current, anchor);
		if (same && player instanceof ServerPlayer serverPlayer) {
			// Vanilla stores nothing here: the returned showMessage has no use.
			PointDefinitions.define(serverPlayer, anchor, false);
		}
		return same;
	}
}
