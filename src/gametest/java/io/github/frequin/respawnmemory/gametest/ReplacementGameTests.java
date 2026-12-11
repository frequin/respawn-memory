package io.github.frequin.respawnmemory.gametest;

import java.util.List;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

import io.github.frequin.respawnmemory.PlayerMemory;
import io.github.frequin.respawnmemory.gametest.SentMessages.Sent;
import io.github.frequin.respawnmemory.memory.Kind;
import io.github.frequin.respawnmemory.memory.Memory;
import io.github.frequin.respawnmemory.memory.Place;
import io.github.frequin.respawnmemory.memory.Point;
import io.github.frequin.respawnmemory.memory.Rules;

/**
 * Replacement radius (issue #2), with the default rules (radius 256). The remembered Points far from the test area are
 * put straight into the Memory: replacement only looks at their place, not at their block.
 */
public class ReplacementGameTests {

	private static final String OVERWORLD = "minecraft:overworld";
	private static final String NETHER = "minecraft:the_nether";

	/** A remembered Point {@code dx, dz} blocks away (horizontally) from {@code from}, an absolute position. */
	private static Point remembered(String dimension, Kind kind, BlockPos from, int dx, int dz) {
		return new Point(new Place(dimension, from.getX() + dx, from.getY(), from.getZ() + dz), kind, 0F, 0F, false);
	}

	private static Point at(String dimension, Kind kind, BlockPos absolute) {
		return remembered(dimension, kind, absolute, 0, 0);
	}

	private static List<Sent> replacedMessages(ServerPlayer player) {
		return SentMessages.to(player.getUUID()).stream().filter(s -> s.key().startsWith("respawn_memory.point.replaced.")).toList();
	}

	private static void assertReplacedMessage(GameTestHelper helper, Sent message, String kind, Point replaced) {
		helper.assertValueEqual(message.key(), "respawn_memory.point.replaced." + kind, "'Respawn point moved' kind");
		helper.assertFalse(message.overlay(), "'Respawn point moved' is not in the chat");
		helper.assertValueEqual(message.args(), List.<Object>of(replaced.x(), replaced.z()), "'Respawn point moved' coordinates");
	}

	private static Sent lastMemorized(ServerPlayer player) {
		return SentMessages.to(player.getUUID()).stream().filter(s -> s.key().equals("respawn_memory.point.memorized")).reduce((a, b) -> b).orElseThrow();
	}

	@GameTest
	public void aBedNearTheMiddlePointReplacesItAndKeepsTheOldest(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, Rules.DEFAULT);
		BlockPos foot = new BlockPos(1, 1, 3);
		BlockPos head = helper.absolutePos(TestBlocks.placeBed(helper, foot));
		Point a = remembered(OVERWORLD, Kind.BED, head, 1000, 0);
		Point b = remembered(OVERWORLD, Kind.BED, head, 100, 0);
		Point c = remembered(OVERWORLD, Kind.BED, head, -1000, 0);
		PlayerMemory.set(player, new Memory(List.of(c, b, a)));

		TestBlocks.useBed(helper, player, foot);

		Point bed = PlayerMemory.get(player).points().getFirst();
		helper.assertValueEqual(PlayerMemory.get(player).points(), List.of(bed, c, a), "Memory after the new bed");
		helper.assertValueEqual(bed.place(), new Place(OVERWORLD, head.getX(), head.getY(), head.getZ()), "the new bed is the head");
		List<Sent> replaced = replacedMessages(player);
		helper.assertValueEqual(replaced.size(), 1, "'Respawn point moved' messages");
		assertReplacedMessage(helper, replaced.getFirst(), "bed", b);
		helper.assertTrue(lastMemorized(player).overlay(), "the creation message left the action bar");
		helper.assertValueEqual(lastMemorized(player).args(), List.<Object>of(3, 3), "'Respawn point memorized' arguments");
		helper.assertFalse(SentMessages.to(player.getUUID()).stream().anyMatch(s -> s.key().equals("respawn_memory.point.forgotten")), "a Point was forgotten");
		TestPlayers.finish(helper, player);
	}

	@GameTest
	public void aBedReplacesEveryNearbyPointWithAMessageEach(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, Rules.DEFAULT);
		BlockPos foot = new BlockPos(1, 1, 3);
		BlockPos head = helper.absolutePos(TestBlocks.placeBed(helper, foot));
		Point far = remembered(OVERWORLD, Kind.BED, head, 0, 2000);
		Point command = remembered(OVERWORLD, Kind.COMMAND, head, 50, -50);
		Point bed = remembered(OVERWORLD, Kind.BED, head, -200, 0);
		PlayerMemory.set(player, new Memory(List.of(command, far, bed)));

		TestBlocks.useBed(helper, player, foot);

		List<Point> points = PlayerMemory.get(player).points();
		helper.assertValueEqual(points.size(), 2, "Points in the Memory");
		helper.assertValueEqual(points.get(1), far, "the far Point is kept");
		List<Sent> replaced = replacedMessages(player);
		helper.assertValueEqual(replaced.size(), 2, "'Respawn point moved' messages");
		assertReplacedMessage(helper, replaced.get(0), "command", command);
		assertReplacedMessage(helper, replaced.get(1), "bed", bed);
		helper.assertValueEqual(lastMemorized(player).args(), List.<Object>of(2, 3), "'Respawn point memorized' arguments");
		TestPlayers.finish(helper, player);
	}

	@GameTest
	public void aBedInTheOverworldDoesNotReplaceAnAnchorInTheNetherAtTheSameCoordinates(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, Rules.DEFAULT);
		BlockPos foot = new BlockPos(1, 1, 3);
		BlockPos head = helper.absolutePos(TestBlocks.placeBed(helper, foot));
		Point anchor = at(NETHER, Kind.ANCHOR, head);
		PlayerMemory.set(player, new Memory(List.of(anchor)));

		TestBlocks.useBed(helper, player, foot);

		List<Point> points = PlayerMemory.get(player).points();
		helper.assertValueEqual(points.size(), 2, "Points in the Memory");
		helper.assertValueEqual(points.get(1), anchor, "the Nether anchor is kept");
		helper.assertTrue(replacedMessages(player).isEmpty(), "a Point was replaced across dimensions");
		TestPlayers.finish(helper, player);
	}

	@GameTest(dimension = NETHER)
	public void anAnchorInTheNetherDoesNotReplaceABedInTheOverworldAtTheSameCoordinates(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, Rules.DEFAULT);
		BlockPos relative = new BlockPos(2, 1, 2);
		TestBlocks.placeChargedAnchor(helper, relative);
		Point bed = at(OVERWORLD, Kind.BED, helper.absolutePos(relative));
		PlayerMemory.set(player, new Memory(List.of(bed)));

		TestBlocks.useAnchor(helper, player, relative);

		List<Point> points = PlayerMemory.get(player).points();
		helper.assertValueEqual(points.size(), 2, "Points in the Memory");
		helper.assertValueEqual(points.getFirst().kind(), Kind.ANCHOR, "the anchor is the head");
		helper.assertValueEqual(points.get(1), bed, "the Overworld bed is kept");
		helper.assertTrue(replacedMessages(player).isEmpty(), "a Point was replaced across dimensions");
		TestPlayers.finish(helper, player);
	}
}
