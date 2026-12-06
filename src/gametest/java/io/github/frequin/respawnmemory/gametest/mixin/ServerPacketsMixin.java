package io.github.frequin.respawnmemory.gametest.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import io.github.frequin.respawnmemory.gametest.SentMessages;

/**
 * Records vanilla's "no respawn block" game event as the chat line the client turns it into, so tests can check that
 * the mod's messages come before it.
 */
@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerPacketsMixin {

	@Inject(method = "send(Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"))
	private void respawnMemoryTest$recordNoRespawnBlock(Packet<?> packet, CallbackInfo ci) {
		if (packet instanceof ClientboundGameEventPacket event
			&& event.getEvent() == ClientboundGameEventPacket.NO_RESPAWN_BLOCK_AVAILABLE
			&& (Object) this instanceof ServerGamePacketListenerImpl game) {
			SentMessages.record(game.player.getUUID(), Component.translatable(SentMessages.NO_RESPAWN_BLOCK), false);
		}
	}
}
