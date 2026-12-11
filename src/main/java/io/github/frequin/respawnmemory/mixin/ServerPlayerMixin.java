package io.github.frequin.respawnmemory.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.server.level.ServerPlayer;

import io.github.frequin.respawnmemory.PointDefinitions;

/**
 * Bed source: a bed sets the respawn point in {@code startSleepInBed}, whenever its rule allows it, even on the same
 * bed (so re-using the head bed reaches us too). Vanilla's chat message is replaced by ours, except in hardcore where
 * vanilla is left alone.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

	@WrapOperation(
		method = "startSleepInBed",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setRespawnPosition(Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;Z)V"))
	private void respawnMemory$defineBedPoint(ServerPlayer player, ServerPlayer.RespawnConfig config, boolean showMessage, Operation<Void> original) {
		original.call(player, config, PointDefinitions.define(player, config, showMessage));
	}
}
