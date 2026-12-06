package io.github.frequin.respawnmemory.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.TeleportTransition;

import io.github.frequin.respawnmemory.RespawnChoices;

/**
 * The choice of the Point at respawn. {@code findRespawnPositionAndUseSpawnBlock} is called on every respawn after a
 * death or the End credits ({@code PlayerList.respawn}) and when leaving the End by its portal once the credits are seen
 * ({@code EndPortalBlock.getPortalDestination}): putting the chosen Point in vanilla's config just before covers both.
 */
@Mixin(ServerPlayer.class)
public abstract class RespawnChoiceMixin {

	@Inject(method = "findRespawnPositionAndUseSpawnBlock", at = @At("HEAD"))
	private void respawnMemory$choosePoint(boolean consumeSpawnBlock, TeleportTransition.PostTeleportTransition postTeleportTransition,
		CallbackInfoReturnable<TeleportTransition> cir) {
		RespawnChoices.choose((ServerPlayer) (Object) this);
	}
}
