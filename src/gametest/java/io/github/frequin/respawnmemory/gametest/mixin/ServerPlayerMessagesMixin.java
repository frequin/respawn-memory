package io.github.frequin.respawnmemory.gametest.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import io.github.frequin.respawnmemory.gametest.SentMessages;

/** Records every system message (chat and action bar) sent to a player, for assertions. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMessagesMixin {

	@Inject(method = "sendSystemMessage(Lnet/minecraft/network/chat/Component;Z)V", at = @At("HEAD"))
	private void respawnMemoryTest$record(Component message, boolean overlay, CallbackInfo ci) {
		SentMessages.record(((ServerPlayer) (Object) this).getUUID(), message, overlay);
	}
}
