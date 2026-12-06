package io.github.frequin.respawnmemory.gametest;

import java.util.Optional;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;

import io.github.frequin.respawnmemory.memory.Rules;

/**
 * Connects mock players the way a real login does: saved player data (including attachments) is loaded before the
 * player is placed, and {@link #leave} saves it. Packets go to an embedded channel and are dropped.
 */
public final class TestPlayers {

	private TestPlayers() {
	}

	/** A new player with a fresh identity. */
	public static ServerPlayer join(GameTestHelper helper) {
		return join(helper, UUID.randomUUID());
	}

	/** Logs in the player with this identity, loading what the server saved for them. */
	public static ServerPlayer join(GameTestHelper helper, UUID id) {
		MinecraftServer server = helper.getLevel().getServer();
		CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(id, "test-mock-player"), false);
		ServerPlayer player = new ServerPlayer(server, helper.getLevel(), cookie.gameProfile(), cookie.clientInformation());
		try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(player.problemPath(), org.slf4j.LoggerFactory.getLogger(TestPlayers.class))) {
			Optional<ValueInput> input = server.getPlayerList()
				.loadPlayerData(player.nameAndId())
				.map(tag -> TagValueInput.create(reporter, server.registryAccess(), tag));
			input.ifPresent(player::load);
		}
		Connection connection = new Connection(PacketFlow.SERVERBOUND);
		new EmbeddedChannel(connection);
		server.getPlayerList().placeNewPlayer(connection, player, cookie);
		return player;
	}

	/** A new player whose Points follow {@code rules} instead of the server's gamerules (see {@link TestRules}). */
	public static ServerPlayer join(GameTestHelper helper, Rules rules) {
		ServerPlayer player = join(helper);
		TestRules.use(player, rules);
		return player;
	}

	/** Disconnects the player, dropping their forced rules; the server saves their data. */
	public static void leave(GameTestHelper helper, ServerPlayer player) {
		TestRules.clear(player);
		helper.getLevel().getServer().getPlayerList().remove(player);
	}

	/** Disconnects the players and ends the test as a success. */
	public static void finish(GameTestHelper helper, ServerPlayer... players) {
		for (ServerPlayer player : players) {
			leave(helper, player);
		}
		helper.succeed();
	}
}
