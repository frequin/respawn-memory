package io.github.frequin.respawnmemory.gametest;

import java.util.List;
import java.util.UUID;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelData;

import io.github.frequin.respawnmemory.PlayerMemory;
import io.github.frequin.respawnmemory.memory.Kind;
import io.github.frequin.respawnmemory.memory.Memory;
import io.github.frequin.respawnmemory.memory.Point;

/** A player without a Memory gets their vanilla respawn point as first Point when they join (issue #5). */
public class VanillaImportGameTests {

	/**
	 * Simulates the mod being added to an existing world: the player left with a vanilla respawn point at
	 * {@code absolute} and no Memory. Vanilla's setter is called directly, bypassing the three wrapped sources.
	 */
	private static UUID leftWithVanillaPointAndNoMemory(GameTestHelper helper, BlockPos absolute) {
		UUID id = UUID.randomUUID();
		ServerPlayer player = TestPlayers.join(helper, id);
		player.setRespawnPosition(vanillaConfig(helper, absolute), false);
		player.removeAttached(PlayerMemory.ATTACHMENT);
		TestPlayers.leave(helper, player);
		return id;
	}

	private static ServerPlayer.RespawnConfig vanillaConfig(GameTestHelper helper, BlockPos absolute) {
		return new ServerPlayer.RespawnConfig(
			LevelData.RespawnData.of(helper.getLevel().dimension(), absolute, 90.0F, 0.0F), false);
	}

	private static BlockPos position(Point point) {
		return new BlockPos(point.x(), point.y(), point.z());
	}

	@GameTest
	public void aVanillaBedIsImportedAsTheFirstPointWithoutMessage(GameTestHelper helper) {
		BlockPos head = helper.absolutePos(TestBlocks.placeBed(helper, new BlockPos(1, 1, 2)));
		UUID id = leftWithVanillaPointAndNoMemory(helper, head);

		ServerPlayer player = TestPlayers.join(helper, id);

		List<Point> points = PlayerMemory.get(player).points();
		helper.assertValueEqual(points.size(), 1, "Points in the Memory");
		helper.assertValueEqual(position(points.getFirst()), head, "imported Point");
		helper.assertValueEqual(points.getFirst().kind(), Kind.BED, "kind of the imported Point");
		helper.assertValueEqual(points.getFirst().yaw(), 90.0F, "orientation of the imported Point");
		helper.assertTrue(SentMessages.to(id).stream().noneMatch(s -> s.key().startsWith("respawn_memory.")),
			"a Respawn Memory message was sent at import");
		TestPlayers.leave(helper, player);
		helper.succeed();
	}

	@GameTest
	public void aFarBedAfterTheImportIsTheSecondPoint(GameTestHelper helper) {
		BlockPos farAway = helper.absolutePos(new BlockPos(1000, 1, 0));
		UUID id = leftWithVanillaPointAndNoMemory(helper, farAway);
		ServerPlayer player = TestPlayers.join(helper, id);
		BlockPos foot = new BlockPos(1, 1, 2);
		TestBlocks.placeBed(helper, foot);

		TestBlocks.useBed(helper, player, foot);

		helper.assertValueEqual(PlayerMemory.get(player).points().size(), 2, "Points in the Memory");
		helper.assertValueEqual(position(PlayerMemory.get(player).points().get(1)), farAway, "imported Point, now second");
		helper.assertValueEqual(PlayerMemory.get(player).points().get(1).kind(), Kind.COMMAND, "kind of a Point without bed or anchor");
		SentMessages.Sent memorized = SentMessages.to(id).stream()
			.filter(s -> s.key().equals("respawn_memory.point.memorized")).reduce((a, b) -> b).orElseThrow();
		helper.assertValueEqual(memorized.args(), List.<Object>of(2, 3), "'Respawn point memorized' arguments");
		TestPlayers.leave(helper, player);
		helper.succeed();
	}

	@GameTest
	public void aPlayerWithoutVanillaPointStartsWithAnEmptyMemory(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);

		helper.assertTrue(player.getRespawnConfig() == null, "a new player has a vanilla respawn point");
		helper.assertValueEqual(PlayerMemory.get(player), Memory.EMPTY, "Memory of a new player");
		TestPlayers.leave(helper, player);
		helper.succeed();
	}

	@GameTest
	public void anExistingEmptyMemoryIsNotReimported(GameTestHelper helper) {
		UUID id = UUID.randomUUID();
		ServerPlayer player = TestPlayers.join(helper, id);
		player.setRespawnPosition(vanillaConfig(helper, helper.absolutePos(new BlockPos(1, 1, 1))), false);
		PlayerMemory.set(player, Memory.EMPTY);
		TestPlayers.leave(helper, player);

		ServerPlayer back = TestPlayers.join(helper, id);

		helper.assertValueEqual(PlayerMemory.get(back), Memory.EMPTY, "Memory emptied before reconnecting");
		TestPlayers.leave(helper, back);
		helper.succeed();
	}
}
