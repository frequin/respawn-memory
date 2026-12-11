package io.github.frequin.respawnmemory.network;

import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import io.github.frequin.respawnmemory.RespawnMemory;

/**
 * The mod is required on the client (docs/adr/0003-required-on-client.md). At the configuration phase, a client
 * that does not advertise the {@link Handshake} channel is disconnected. The client advertises it by
 * registering a receiver for it.
 */
public final class ClientRequirement {

	/** Literal text: a client without the mod has none of our translations. */
	private static final String REFUSAL_TEXT =
			"This server requires the Respawn Memory mod (respawn_memory). Install it on your client to join.";

	/** Empty marker payload whose channel proves the client has the mod. */
	public record Handshake() implements CustomPacketPayload {
		public static final Type<Handshake> TYPE =
				new Type<>(Identifier.fromNamespaceAndPath(RespawnMemory.MOD_ID, "handshake"));
		public static final StreamCodec<FriendlyByteBuf, Handshake> CODEC = StreamCodec.unit(new Handshake());

		@Override
		public Type<Handshake> type() {
			return TYPE;
		}
	}

	private ClientRequirement() {
	}

	/** Common init (both sides): declares the handshake channel and refuses modless clients on a server. */
	public static void register() {
		PayloadTypeRegistry.clientboundConfiguration().register(Handshake.TYPE, Handshake.CODEC);
		ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
			Component refusal = refusal(type -> ServerConfigurationNetworking.canSend(handler, type));
			if (refusal != null) {
				handler.disconnect(refusal);
			}
		});
	}

	/**
	 * The message to disconnect a client with, or {@code null} to let it in.
	 *
	 * @param clientCanReceive whether the client advertised a receiver for the given channel
	 */
	public static @Nullable Component refusal(Predicate<CustomPacketPayload.Type<?>> clientCanReceive) {
		return clientCanReceive.test(Handshake.TYPE) ? null : Component.literal(REFUSAL_TEXT);
	}

}
