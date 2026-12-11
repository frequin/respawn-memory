package io.github.frequin.respawnmemory.gametest;

import java.util.List;
import java.util.UUID;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;

import io.github.frequin.respawnmemory.PlayerMemory;
import io.github.frequin.respawnmemory.gametest.SentMessages.Sent;
import io.github.frequin.respawnmemory.memory.Kind;
import io.github.frequin.respawnmemory.memory.Memory;
import io.github.frequin.respawnmemory.memory.Place;
import io.github.frequin.respawnmemory.memory.Point;

/** In a hardcore world the mod does nothing: vanilla alone, no Memory, no message (issue #6). Hardcore: {@link TestHardcore}. */
public class HardcoreGameTests {

	private static final String VANILLA_SET_SPAWN = "block.minecraft.set_spawn";

	private static List<Sent> modMessages(ServerPlayer player) {
		return SentMessages.to(player.getUUID()).stream().filter(s -> s.key().startsWith("respawn_memory.")).toList();
	}

	private static void assertUntouchedByTheMod(GameTestHelper helper, ServerPlayer player) {
		helper.assertFalse(player.hasAttached(PlayerMemory.ATTACHMENT), "a Memory was created");
		helper.assertValueEqual(modMessages(player), List.of(), "messages of the mod");
	}

	private static void assertVanillaPointAt(GameTestHelper helper, ServerPlayer player, BlockPos relative) {
		helper.assertTrue(player.getRespawnConfig() != null, "vanilla set no respawn point");
		helper.assertValueEqual(player.getRespawnConfig().respawnData().pos(), helper.absolutePos(relative), "vanilla respawn position");
	}

	private static boolean sentVanillaSetSpawn(ServerPlayer player) {
		return SentMessages.to(player.getUUID()).stream().anyMatch(s -> s.key().equals(VANILLA_SET_SPAWN));
	}

	@GameTest(environment = TestHardcore.ENVIRONMENT)
	public void aBedOnlySetsTheVanillaPointWithItsMessage(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		BlockPos foot = new BlockPos(1, 1, 2);
		BlockPos head = TestBlocks.placeBed(helper, foot);

		TestBlocks.useBed(helper, player, foot);

		assertVanillaPointAt(helper, player, head);
		helper.assertTrue(sentVanillaSetSpawn(player), "vanilla 'Respawn point set' was not sent");
		assertUntouchedByTheMod(helper, player);
		TestPlayers.leave(helper, player);
		helper.succeed();
	}

	@GameTest(environment = TestHardcore.ENVIRONMENT, dimension = "minecraft:the_nether")
	public void anAnchorOnlySetsTheVanillaPointAndStaysSilentTheSecondTime(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		BlockPos anchor = new BlockPos(2, 1, 2);
		TestBlocks.placeChargedAnchor(helper, anchor);

		TestBlocks.useAnchor(helper, player, anchor);

		assertVanillaPointAt(helper, player, anchor);
		helper.assertTrue(sentVanillaSetSpawn(player), "vanilla 'Respawn point set' was not sent");
		int sentBefore = SentMessages.to(player.getUUID()).size();

		TestBlocks.useAnchor(helper, player, anchor);

		helper.assertValueEqual(SentMessages.to(player.getUUID()).size(), sentBefore, "messages on the already set anchor (vanilla is silent)");
		assertUntouchedByTheMod(helper, player);
		TestPlayers.leave(helper, player);
		helper.succeed();
	}

	@GameTest(environment = TestHardcore.ENVIRONMENT)
	public void spawnpointOnlySetsTheVanillaPoint(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		BlockPos pos = new BlockPos(3, 1, 3);
		BlockPos absolute = helper.absolutePos(pos);
		CommandSourceStack source = player.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS);

		helper.getLevel().getServer().getCommands().performPrefixedCommand(source,
			"spawnpoint @s " + absolute.getX() + " " + absolute.getY() + " " + absolute.getZ());

		assertVanillaPointAt(helper, player, pos);
		helper.assertTrue(SentMessages.to(player.getUUID()).stream().anyMatch(s -> s.key().equals("commands.spawnpoint.success.single")),
			"the vanilla command feedback was not sent");
		assertUntouchedByTheMod(helper, player);
		TestPlayers.leave(helper, player);
		helper.succeed();
	}

	@GameTest(environment = TestHardcore.ENVIRONMENT)
	public void joiningWithAVanillaPointImportsNothing(GameTestHelper helper) {
		UUID id = UUID.randomUUID();
		ServerPlayer first = TestPlayers.join(helper, id);
		BlockPos head = TestBlocks.placeBed(helper, new BlockPos(1, 1, 2));
		first.setRespawnPosition(new ServerPlayer.RespawnConfig(
			LevelData.RespawnData.of(helper.getLevel().dimension(), helper.absolutePos(head), 0F, 0F), false), false);
		TestPlayers.leave(helper, first);

		ServerPlayer player = TestPlayers.join(helper, id);

		assertVanillaPointAt(helper, player, head);
		assertUntouchedByTheMod(helper, player);
		TestPlayers.leave(helper, player);
		helper.succeed();
	}

	/** A Memory left from before the world was hardcore cannot exist in play, but the hooks must ignore it anyway. */
	@GameTest(environment = TestHardcore.ENVIRONMENT, maxTicks = 40)
	public void deathIsVanillaHardcoreDeathAtTheVanillaPointIgnoringTheMemory(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
		BlockPos vanillaBed = TestBlocks.placeBed(helper, new BlockPos(1, 1, 6));
		BlockPos memoryBed = TestBlocks.placeBed(helper, new BlockPos(5, 1, 3));
		BlockPos memoryHead = helper.absolutePos(memoryBed);
		Memory memory = new Memory(List.of(new Point(
			new Place(helper.getLevel().dimension().identifier().toString(), memoryHead.getX(), memoryHead.getY(), memoryHead.getZ()),
			Kind.BED, 0F, 0F, false)));
		PlayerMemory.set(player, memory);
		player.setRespawnPosition(new ServerPlayer.RespawnConfig(
			LevelData.RespawnData.of(helper.getLevel().dimension(), helper.absolutePos(vanillaBed), 0F, 0F), false), false);

		// A mock player is invulnerable until its client has loaded: no health is all vanilla checks before respawning.
		player.setGameMode(GameType.SURVIVAL);
		player.setHealth(0.0F);
		player.connection.handleClientCommand(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.PERFORM_RESPAWN));
		ServerPlayer respawned = player.connection.player;

		helper.assertTrue(respawned != player, "the player did not respawn");
		helper.assertTrue(respawned.isSpectator(), "vanilla hardcore death did not make the player a spectator");
		double distance = respawned.position().distanceTo(Vec3.atBottomCenterOf(helper.absolutePos(vanillaBed)));
		helper.assertTrue(distance < 2.5, "respawned at " + respawned.position() + ", " + distance + " blocks from the vanilla bed");
		helper.assertValueEqual(PlayerMemory.get(respawned), memory, "Memory after the death");
		helper.assertValueEqual(modMessages(respawned), List.of(), "messages of the mod");
		TestPlayers.leave(helper, respawned);
		helper.succeed();
	}
}
