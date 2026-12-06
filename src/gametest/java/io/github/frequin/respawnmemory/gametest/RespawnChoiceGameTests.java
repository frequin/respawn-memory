package io.github.frequin.respawnmemory.gametest;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import io.github.frequin.respawnmemory.PlayerMemory;
import io.github.frequin.respawnmemory.Points;
import io.github.frequin.respawnmemory.gametest.SentMessages.Sent;
import io.github.frequin.respawnmemory.memory.Kind;
import io.github.frequin.respawnmemory.memory.Memory;
import io.github.frequin.respawnmemory.memory.Place;
import io.github.frequin.respawnmemory.memory.Point;

/** Respawn at the most recent valid Point, skipped Points and their messages, End exit (issue #3). */
public class RespawnChoiceGameTests {

	/** Bed feet, west to east; heads are one block north. Far enough apart for their stand-up spots not to overlap. */
	private static final BlockPos FOOT_A = new BlockPos(1, 1, 6);
	private static final BlockPos FOOT_B = new BlockPos(4, 1, 6);
	private static final BlockPos FOOT_C = new BlockPos(4, 1, 2);

	// --- arrangement -------------------------------------------------------------------------------------------

	private static void floor(GameTestHelper helper) {
		for (int x = 0; x < 8; x++) {
			for (int z = 0; z < 8; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
	}

	private static Point point(GameTestHelper helper, BlockPos relative, Kind kind) {
		BlockPos pos = helper.absolutePos(relative);
		String dimension = helper.getLevel().dimension().identifier().toString();
		return new Point(new Place(dimension, pos.getX(), pos.getY(), pos.getZ()), kind, 0F, 0F, false);
	}

	/** A Point at the origin of the test, in a dimension the server does not have (a removed modded dimension). */
	private static Point inMissingDimension(GameTestHelper helper, Kind kind) {
		BlockPos pos = helper.absolutePos(BlockPos.ZERO);
		return new Point(new Place("respawn_memory:missing", pos.getX(), pos.getY(), pos.getZ()), kind, 0F, 0F, false);
	}

	/** The same Point, forced as {@code /spawnpoint} sets it. */
	private static Point forced(Point point) {
		return new Point(point.place(), point.kind(), point.yaw(), point.pitch(), true);
	}

	/** Gives the player this Memory, most recent first, with vanilla's point on the head (as after defining them). */
	private static void remember(ServerPlayer player, Point... mostRecentFirst) {
		PlayerMemory.set(player, new Memory(List.of(mostRecentFirst)));
		player.setRespawnPosition(Points.toRespawnConfig(mostRecentFirst[0]), false);
	}

	/** Three beds A (oldest), B, C (most recent), C blue, in the Memory. */
	private static Point[] threeBeds(GameTestHelper helper, ServerPlayer player) {
		floor(helper);
		Point a = point(helper, TestBlocks.placeBed(helper, FOOT_A, DyeColor.RED), Kind.BED);
		Point b = point(helper, TestBlocks.placeBed(helper, FOOT_B, DyeColor.RED), Kind.BED);
		Point c = point(helper, TestBlocks.placeBed(helper, FOOT_C, DyeColor.BLUE), Kind.BED);
		remember(player, c, b, a);
		return new Point[] { a, b, c };
	}

	/** Fills the space around the bed whose foot is {@code foot} with stone, leaving the bed itself. */
	private static void obstruct(GameTestHelper helper, BlockPos foot, Block block) {
		BlockPos head = foot.north();
		for (int x = foot.getX() - 2; x <= foot.getX() + 2; x++) {
			for (int z = head.getZ() - 2; z <= foot.getZ() + 2; z++) {
				for (int y = 1; y <= 4; y++) {
					BlockPos pos = new BlockPos(x, y, z);
					if (!pos.equals(foot) && !pos.equals(head) && x >= 0 && x < 8 && z >= 0 && z < 8) {
						helper.setBlock(pos, block);
					}
				}
			}
		}
	}

	private static ServerPlayer die(GameTestHelper helper, ServerPlayer player) {
		player.kill((ServerLevel) player.level());
		return helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
	}

	// --- assertions --------------------------------------------------------------------------------------------

	private static void assertRespawnedAt(GameTestHelper helper, ServerPlayer player, Point point) {
		helper.assertValueEqual(player.level().dimension().identifier().toString(), point.dimension(), "respawn dimension");
		Vec3 block = Vec3.atBottomCenterOf(Points.blockPos(point));
		double distance = player.position().distanceTo(block);
		helper.assertTrue(distance < 2.5, "respawned at " + player.position() + ", " + distance + " blocks from the Point " + block);
	}

	private static void assertMemory(GameTestHelper helper, ServerPlayer player, Point... mostRecentFirst) {
		helper.assertValueEqual(PlayerMemory.get(player).points(), List.of(mostRecentFirst), "Points of the Memory, most recent first");
	}

	private static List<Sent> skippedMessages(ServerPlayer player) {
		return SentMessages.to(player.getUUID()).stream().filter(s -> s.key().startsWith("respawn_memory.skipped.")).toList();
	}

	/** Skipped Point messages and vanilla's "no respawn block" message, in sending order. */
	private static List<String> skippedAndVanillaMessages(ServerPlayer player) {
		return SentMessages.to(player.getUUID()).stream().map(Sent::key)
			.filter(k -> k.startsWith("respawn_memory.skipped.") || k.equals(SentMessages.NO_RESPAWN_BLOCK)).toList();
	}

	private static void assertSkipped(GameTestHelper helper, Sent message, String key, Point point) {
		helper.assertValueEqual(message.key(), key, "skipped Point message");
		helper.assertFalse(message.overlay(), "skipped Point message is not in the chat");
		helper.assertValueEqual(message.args(), List.<Object>of(point.x(), point.y(), point.z()), "skipped Point coordinates");
	}

	// --- tests -------------------------------------------------------------------------------------------------

	@GameTest(maxTicks = 40)
	public void dyingRespawnsAtTheMostRecentPoint(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);

		ServerPlayer respawned = die(helper, player);

		assertRespawnedAt(helper, respawned, beds[2]);
		assertMemory(helper, respawned, beds[2], beds[1], beds[0]);
		helper.assertTrue(skippedMessages(respawned).isEmpty(), "a Point was skipped");
		TestPlayers.finish(helper, respawned);
	}

	@GameTest(maxTicks = 40)
	public void aBrokenBedIsSkippedAndRemoved(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);
		helper.destroyBlock(FOOT_C.north());
		helper.assertBlockNotPresent(Blocks.BED.pick(DyeColor.BLUE), FOOT_C);

		ServerPlayer respawned = die(helper, player);

		assertRespawnedAt(helper, respawned, beds[1]);
		assertMemory(helper, respawned, beds[1], beds[0]);
		List<Sent> skipped = skippedMessages(respawned);
		helper.assertValueEqual(skipped.size(), 1, "skipped Point messages");
		assertSkipped(helper, skipped.getFirst(), "respawn_memory.skipped.bed.gone", beds[2]);
		TestPlayers.finish(helper, respawned);
	}

	@GameTest(maxTicks = 40)
	public void aBedWithOnlyItsFootLeftIsSkippedAndRemoved(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);
		// Remove the head without updating its neighbours: the foot stays, alone.
		helper.getLevel().setBlock(helper.absolutePos(FOOT_C.north()), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		helper.assertBlockPresent(Blocks.BED.pick(DyeColor.BLUE), FOOT_C);

		ServerPlayer respawned = die(helper, player);

		assertRespawnedAt(helper, respawned, beds[1]);
		assertMemory(helper, respawned, beds[1], beds[0]);
		assertSkipped(helper, skippedMessages(respawned).getFirst(), "respawn_memory.skipped.bed.gone", beds[2]);
		TestPlayers.finish(helper, respawned);
	}

	@GameTest(maxTicks = 40)
	public void anObstructedBedIsSkippedButKeptAndServesAgainOnceCleared(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);
		obstruct(helper, FOOT_C, Blocks.STONE);

		ServerPlayer respawned = die(helper, player);

		assertRespawnedAt(helper, respawned, beds[1]);
		assertMemory(helper, respawned, beds[2], beds[1], beds[0]);
		List<Sent> skipped = skippedMessages(respawned);
		helper.assertValueEqual(skipped.size(), 1, "skipped Point messages");
		assertSkipped(helper, skipped.getFirst(), "respawn_memory.skipped.bed.obstructed", beds[2]);

		obstruct(helper, FOOT_C, Blocks.AIR);
		ServerPlayer again = die(helper, respawned);

		assertRespawnedAt(helper, again, beds[2]);
		assertMemory(helper, again, beds[2], beds[1], beds[0]);
		helper.assertValueEqual(skippedMessages(again).size(), 1, "skipped Point messages after clearing the bed");
		TestPlayers.finish(helper, again);
	}

	@GameTest(maxTicks = 40)
	public void respawningOnAnOlderPointDoesNotAnnounceNorReorder(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);
		obstruct(helper, FOOT_C, Blocks.STONE);
		int memorizedBefore = PointCreationGameTests.memorizedMessages(player);

		ServerPlayer respawned = die(helper, player);

		helper.assertValueEqual(PointCreationGameTests.memorizedMessages(respawned), memorizedBefore, "'Respawn point memorized' messages");
		assertMemory(helper, respawned, beds[2], beds[1], beds[0]);
		TestPlayers.finish(helper, respawned);
	}

	@GameTest(maxTicks = 40)
	public void withNoValidPointTheWorldSpawnIsUsedAfterTheSkippedMessagesAndVanillasMessage(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);
		helper.destroyBlock(FOOT_C.north());
		obstruct(helper, FOOT_B, Blocks.STONE);
		helper.destroyBlock(FOOT_A.north());

		ServerPlayer respawned = die(helper, player);

		helper.assertTrue(respawned.getRespawnConfig() == null, "vanilla did not fall back to the world spawn");
		assertMemory(helper, respawned, beds[1]);
		List<String> keys = new ArrayList<>(SentMessages.to(respawned.getUUID()).stream().map(Sent::key)
			.filter(k -> k.startsWith("respawn_memory.skipped.") || k.equals(SentMessages.NO_RESPAWN_BLOCK)).toList());
		helper.assertValueEqual(keys, List.of(
			"respawn_memory.skipped.bed.gone", "respawn_memory.skipped.bed.obstructed", "respawn_memory.skipped.bed.gone",
			SentMessages.NO_RESPAWN_BLOCK), "messages, in order");
		TestPlayers.finish(helper, respawned);
	}

	/** No valid Point and nothing left in the Memory: vanilla must still fail on a config of ours and say so. */
	@GameTest(maxTicks = 40)
	public void withOnlyAPointInAMissingDimensionTheWorldSpawnIsUsedWithVanillasMessage(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point lost = inMissingDimension(helper, Kind.BED);
		remember(player, lost);

		ServerPlayer respawned = die(helper, player);

		helper.assertTrue(respawned.getRespawnConfig() == null, "vanilla did not fall back to the world spawn");
		assertMemory(helper, respawned);
		helper.assertValueEqual(skippedAndVanillaMessages(respawned), List.of("respawn_memory.skipped.bed.gone", SentMessages.NO_RESPAWN_BLOCK), "messages, in order");
		TestPlayers.finish(helper, respawned);
	}

	@GameTest(maxTicks = 40)
	public void aRemovedHeadInAMissingDimensionDoesNotSilenceVanillasMessage(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);
		Point lost = inMissingDimension(helper, Kind.BED);
		remember(player, lost, beds[1]);
		obstruct(helper, FOOT_B, Blocks.STONE);

		ServerPlayer respawned = die(helper, player);

		helper.assertTrue(respawned.getRespawnConfig() == null, "vanilla did not fall back to the world spawn");
		assertMemory(helper, respawned, beds[1]);
		helper.assertValueEqual(skippedAndVanillaMessages(respawned), List.of(
			"respawn_memory.skipped.bed.gone", "respawn_memory.skipped.bed.obstructed", SentMessages.NO_RESPAWN_BLOCK), "messages, in order");
		TestPlayers.finish(helper, respawned);
	}

	/**
	 * What the import makes of a vanilla point whose bed or anchor vanished before the mod was added: a command Point
	 * that is not forced. Only {@code /spawnpoint} makes command Points, always forced: this one has no block to come back.
	 */
	@GameTest(maxTicks = 40)
	public void anImportedPointWithoutItsBedIsSkippedAndRemoved(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);
		Point imported = point(helper, new BlockPos(6, 1, 6), Kind.COMMAND);
		remember(player, imported, beds[1]);

		ServerPlayer respawned = die(helper, player);

		assertRespawnedAt(helper, respawned, beds[1]);
		assertMemory(helper, respawned, beds[1]);
		List<Sent> skipped = skippedMessages(respawned);
		helper.assertValueEqual(skipped.size(), 1, "skipped Point messages");
		assertSkipped(helper, skipped.getFirst(), "respawn_memory.skipped.command.gone", imported);
		TestPlayers.finish(helper, respawned);
	}

	@GameTest(maxTicks = 40)
	public void anObstructedSpawnpointIsSkippedButKept(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);
		BlockPos pos = new BlockPos(6, 1, 6);
		helper.setBlock(pos, Blocks.STONE);
		Point spawnpoint = forced(point(helper, pos, Kind.COMMAND));
		remember(player, spawnpoint, beds[1]);

		ServerPlayer respawned = die(helper, player);

		assertRespawnedAt(helper, respawned, beds[1]);
		assertMemory(helper, respawned, spawnpoint, beds[1]);
		assertSkipped(helper, skippedMessages(respawned).getFirst(), "respawn_memory.skipped.command.obstructed", spawnpoint);
		TestPlayers.finish(helper, respawned);
	}

	@GameTest(maxTicks = 40)
	public void anEmptyMemoryKeepsVanillaBehaviour(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);

		ServerPlayer respawned = die(helper, player);

		helper.assertTrue(PlayerMemory.get(respawned).points().isEmpty(), "the Memory is not empty");
		helper.assertFalse(SentMessages.to(respawned.getUUID()).stream().anyMatch(s -> s.key().startsWith("respawn_memory.")), "a message of the mod was sent");
		helper.assertFalse(SentMessages.to(respawned.getUUID()).stream().anyMatch(s -> s.key().equals(SentMessages.NO_RESPAWN_BLOCK)), "vanilla's 'no respawn block' was sent");
		TestPlayers.finish(helper, respawned);
	}

	@GameTest(dimension = "minecraft:the_nether", maxTicks = 40)
	public void aChargedNetherAnchorServesADeathInTheOverworldAndLosesOneCharge(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		floor(helper);
		BlockPos pos = new BlockPos(3, 1, 3);
		TestBlocks.placeAnchor(helper, pos, 2);
		Point anchor = point(helper, pos, Kind.ANCHOR);
		remember(player, anchor);
		ServerLevel overworld = helper.getLevel().getServer().getLevel(Level.OVERWORLD);
		player.teleport(new TeleportTransition(overworld, Vec3.atBottomCenterOf(overworld.getRespawnData().pos()), Vec3.ZERO, 0F, 0F, TeleportTransition.DO_NOTHING));
		helper.assertValueEqual(player.level().dimension(), Level.OVERWORLD, "dimension of the death");

		ServerPlayer respawned = die(helper, player);

		assertRespawnedAt(helper, respawned, anchor);
		helper.assertBlockProperty(pos, RespawnAnchorBlock.CHARGE, 1);
		assertMemory(helper, respawned, anchor);
		TestPlayers.finish(helper, respawned);
	}

	@GameTest(dimension = "minecraft:the_nether", maxTicks = 40)
	public void anEmptyAnchorIsSkippedButKept(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		floor(helper);
		BlockPos emptyPos = new BlockPos(1, 1, 1);
		BlockPos chargedPos = new BlockPos(5, 1, 5);
		TestBlocks.placeAnchor(helper, emptyPos, 0);
		TestBlocks.placeAnchor(helper, chargedPos, 3);
		Point empty = point(helper, emptyPos, Kind.ANCHOR);
		Point charged = point(helper, chargedPos, Kind.ANCHOR);
		remember(player, empty, charged);

		ServerPlayer respawned = die(helper, player);

		assertRespawnedAt(helper, respawned, charged);
		helper.assertBlockProperty(chargedPos, RespawnAnchorBlock.CHARGE, 2);
		assertMemory(helper, respawned, empty, charged);
		List<Sent> skipped = skippedMessages(respawned);
		helper.assertValueEqual(skipped.size(), 1, "skipped Point messages");
		assertSkipped(helper, skipped.getFirst(), "respawn_memory.skipped.anchor.empty", empty);
		TestPlayers.finish(helper, respawned);
	}

	@GameTest(maxTicks = 40)
	public void leavingTheEndAfterTheCreditsArrivesAtTheMostRecentValidPoint(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);
		helper.destroyBlock(FOOT_C.north());

		// What the client's "respawn" after the credits triggers.
		ServerPlayer back = helper.getLevel().getServer().getPlayerList().respawn(player, true, Entity.RemovalReason.CHANGED_DIMENSION);

		assertRespawnedAt(helper, back, beds[1]);
		assertMemory(helper, back, beds[1], beds[0]);
		assertSkipped(helper, skippedMessages(back).getFirst(), "respawn_memory.skipped.bed.gone", beds[2]);
		TestPlayers.finish(helper, back);
	}

	@GameTest(maxTicks = 40)
	public void theEndPortalOnceTheCreditsAreSeenLeadsToTheMostRecentValidPoint(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Point[] beds = threeBeds(helper, player);
		obstruct(helper, FOOT_C, Blocks.STONE);
		ServerLevel end = helper.getLevel().getServer().getLevel(Level.END);

		TeleportTransition destination = ((EndPortalBlock) Blocks.END_PORTAL).getPortalDestination(end, player, BlockPos.ZERO);

		helper.assertTrue(destination != null, "no destination");
		helper.assertValueEqual(destination.newLevel().dimension(), Level.OVERWORLD, "destination dimension");
		double distance = destination.position().distanceTo(Vec3.atBottomCenterOf(Points.blockPos(beds[1])));
		helper.assertTrue(distance < 2.5, "destination " + destination.position() + " is " + distance + " blocks from B");
		assertMemory(helper, player, beds[2], beds[1], beds[0]);
		assertSkipped(helper, skippedMessages(player).getFirst(), "respawn_memory.skipped.bed.obstructed", beds[2]);
		TestPlayers.finish(helper, player);
	}
}
