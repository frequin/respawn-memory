package io.github.frequin.respawnmemory.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.server.commands.SetSpawnCommand;
import net.minecraft.server.level.ServerPlayer;

import io.github.frequin.respawnmemory.PointDefinitions;

/**
 * {@code /spawnpoint} source: each targeted player gets the Point in their own Memory and our messages. Vanilla calls
 * the setter even for the position already set, and its command feedback to the caller is left untouched.
 */
@Mixin(SetSpawnCommand.class)
public abstract class SetSpawnCommandMixin {

	@WrapOperation(
		method = "setSpawn",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setRespawnPosition(Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;Z)V"))
	private static void respawnMemory$defineCommandPoint(ServerPlayer target, ServerPlayer.RespawnConfig config, boolean showMessage, Operation<Void> original) {
		original.call(target, config, PointDefinitions.define(target, config, showMessage));
	}
}
