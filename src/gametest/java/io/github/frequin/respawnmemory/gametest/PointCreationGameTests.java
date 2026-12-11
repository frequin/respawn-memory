package io.github.frequin.respawnmemory.gametest;

import java.util.List;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionSet;

import io.github.frequin.respawnmemory.PlayerMemory;
import io.github.frequin.respawnmemory.Points;
import io.github.frequin.respawnmemory.gametest.SentMessages.Sent;
import io.github.frequin.respawnmemory.memory.Kind;
import io.github.frequin.respawnmemory.memory.Point;

/**
 * Creation of Points from beds, anchors and /spawnpoint: reuse, forgetting, messages (issue #1). The players have
 * replacement off: these tests put Points a few blocks apart (replacement: {@link ReplacementGameTests}).
 */
public class PointCreationGameTests {

	private static void assertHead(GameTestHelper helper, ServerPlayer player, Kind kind, BlockPos relative) {
		List<Point> points = PlayerMemory.get(player).points();
		helper.assertFalse(points.isEmpty(), "the Memory is empty");
		Point head = points.getFirst();
		BlockPos absolute = helper.absolutePos(relative);
		helper.assertValueEqual(head.kind(), kind, "kind of the most recent Point");
		helper.assertValueEqual(new BlockPos(head.x(), head.y(), head.z()), absolute, "most recent Point");
		helper.assertValueEqual(player.getRespawnConfig().respawnData().pos(), absolute, "vanilla respawn position");
	}

	private static void assertLastMemorizedMessage(GameTestHelper helper, ServerPlayer player, int count, int size) {
		List<Sent> sent = SentMessages.to(player.getUUID());
		helper.assertFalse(sent.stream().anyMatch(s -> s.key().equals("block.minecraft.set_spawn")), "vanilla 'Respawn point set' was sent");
		Sent memorized = sent.stream().filter(s -> s.key().equals("respawn_memory.point.memorized")).reduce((a, b) -> b).orElse(null);
		helper.assertTrue(memorized != null, "no 'Respawn point memorized' message");
		helper.assertTrue(memorized.overlay(), "'Respawn point memorized' is not in the action bar");
		helper.assertValueEqual(memorized.args(), List.<Object>of(count, size), "'Respawn point memorized' arguments");
	}

	@GameTest
	public void aBedMemorizesTheFirstPoint(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		BlockPos head = TestBlocks.placeBed(helper, new BlockPos(1, 1, 2));

		TestBlocks.useBed(helper, player, new BlockPos(1, 1, 2));

		assertHead(helper, player, Kind.BED, head);
		helper.assertValueEqual(PlayerMemory.get(player).points().size(), 1, "Points in the Memory");
		assertLastMemorizedMessage(helper, player, 1, 3);
		TestPlayers.finish(helper, player);
	}

	@GameTest
	public void aFourthBedForgetsTheOldestWithAChatMessage(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		BlockPos[] feet = { new BlockPos(0, 1, 3), new BlockPos(2, 1, 3), new BlockPos(4, 1, 3), new BlockPos(6, 1, 3) };
		BlockPos[] heads = new BlockPos[feet.length];
		for (int i = 0; i < feet.length; i++) {
			heads[i] = TestBlocks.placeBed(helper, feet[i]);
		}

		for (int i = 0; i < 3; i++) {
			TestBlocks.useBed(helper, player, feet[i]);
		}
		assertLastMemorizedMessage(helper, player, 3, 3);
		helper.assertTrue(forgottenMessages(player).isEmpty(), "a Point was forgotten before the Memory was full");

		TestBlocks.useBed(helper, player, feet[3]);

		assertLastMemorizedMessage(helper, player, 3, 3);
		assertMemory(helper, player, heads[3], heads[2], heads[1]);
		List<Sent> forgotten = forgottenMessages(player);
		helper.assertValueEqual(forgotten.size(), 1, "'Point forgotten' messages");
		Sent message = forgotten.getFirst();
		helper.assertFalse(message.overlay(), "'Point forgotten' is not in the chat");
		BlockPos oldest = helper.absolutePos(heads[0]);
		helper.assertValueEqual(message.args().subList(1, 4), List.<Object>of(oldest.getX(), oldest.getY(), oldest.getZ()), "forgotten Point coordinates");
		helper.assertValueEqual(translationKey(message.args().get(0)), "respawn_memory.kind.bed", "forgotten Point kind");
		helper.assertValueEqual(translationKey(message.args().get(4)), "respawn_memory.dimension.minecraft.overworld", "forgotten Point dimension");
		TestPlayers.finish(helper, player);
	}

	@GameTest
	public void reusingTheOldestBedMovesItToTheHeadWithoutDuplicate(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		BlockPos[] feet = { new BlockPos(0, 1, 3), new BlockPos(2, 1, 3), new BlockPos(4, 1, 3) };
		BlockPos[] heads = new BlockPos[feet.length];
		for (int i = 0; i < feet.length; i++) {
			heads[i] = TestBlocks.placeBed(helper, feet[i]);
			TestBlocks.useBed(helper, player, feet[i]);
		}

		TestBlocks.useBed(helper, player, feet[0]);

		assertMemory(helper, player, heads[0], heads[2], heads[1]);
		assertHead(helper, player, Kind.BED, heads[0]);
		assertLastMemorizedMessage(helper, player, 3, 3);
		helper.assertTrue(forgottenMessages(player).isEmpty(), "reusing a Point forgot another one");
		TestPlayers.finish(helper, player);
	}

	@GameTest
	public void reusingTheHeadBedKeepsTheOrderAndStillAnnouncesIt(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		BlockPos[] feet = { new BlockPos(0, 1, 3), new BlockPos(2, 1, 3) };
		BlockPos[] heads = new BlockPos[feet.length];
		for (int i = 0; i < feet.length; i++) {
			heads[i] = TestBlocks.placeBed(helper, feet[i]);
			TestBlocks.useBed(helper, player, feet[i]);
		}
		int memorizedBefore = memorizedMessages(player);

		TestBlocks.useBed(helper, player, feet[1]);

		assertMemory(helper, player, heads[1], heads[0]);
		helper.assertValueEqual(memorizedMessages(player), memorizedBefore + 1, "'Respawn point memorized' messages");
		assertLastMemorizedMessage(helper, player, 2, 3);
		TestPlayers.finish(helper, player);
	}

	@GameTest(dimension = "minecraft:the_nether")
	public void aChargedAnchorInTheNetherMemorizesAnAnchorPoint(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		BlockPos anchor = new BlockPos(2, 1, 2);
		TestBlocks.placeChargedAnchor(helper, anchor);

		TestBlocks.useAnchor(helper, player, anchor);

		assertHead(helper, player, Kind.ANCHOR, anchor);
		helper.assertValueEqual(PlayerMemory.get(player).points().getFirst().dimension(), "minecraft:the_nether", "dimension of the Point");
		assertLastMemorizedMessage(helper, player, 1, 3);
		TestPlayers.finish(helper, player);
	}

	@GameTest(dimension = "minecraft:the_nether")
	public void reusingTheHeadAnchorStillAnnouncesIt(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		BlockPos first = new BlockPos(1, 1, 2);
		BlockPos second = new BlockPos(5, 1, 2);
		TestBlocks.placeChargedAnchor(helper, first);
		TestBlocks.placeChargedAnchor(helper, second);
		TestBlocks.useAnchor(helper, player, first);
		TestBlocks.useAnchor(helper, player, second);
		int memorizedBefore = memorizedMessages(player);

		TestBlocks.useAnchor(helper, player, second);

		assertMemory(helper, player, second, first);
		helper.assertValueEqual(memorizedMessages(player), memorizedBefore + 1, "'Respawn point memorized' messages");
		assertLastMemorizedMessage(helper, player, 2, 3);
		TestPlayers.finish(helper, player);
	}

	@GameTest(dimension = "minecraft:the_nether")
	public void reusingAnAnchorThatIsVanillasPointButNotTheHeadMovesItToTheHead(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		BlockPos first = new BlockPos(1, 1, 2);
		BlockPos second = new BlockPos(5, 1, 2);
		TestBlocks.placeChargedAnchor(helper, first);
		TestBlocks.placeChargedAnchor(helper, second);
		TestBlocks.useAnchor(helper, player, first);
		TestBlocks.useAnchor(helper, player, second);
		// What a respawn on the second Point leaves behind: vanilla's point is no longer the head.
		player.setRespawnPosition(Points.toRespawnConfig(PlayerMemory.get(player).points().get(1)), false);

		TestBlocks.useAnchor(helper, player, first);

		assertMemory(helper, player, first, second);
		assertLastMemorizedMessage(helper, player, 2, 3);
		TestPlayers.finish(helper, player);
	}

	@GameTest
	public void spawnpointOnAnotherPlayerMemorizesACommandPointForThatPlayerOnly(GameTestHelper helper) {
		ServerPlayer caller = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		ServerPlayer target = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		BlockPos pos = new BlockPos(3, 1, 3);
		BlockPos absolute = helper.absolutePos(pos);
		CommandSourceStack source = caller.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS);

		helper.getLevel().getServer().getCommands().performPrefixedCommand(source,
			"execute as " + target.getStringUUID() + " run spawnpoint @s " + absolute.getX() + " " + absolute.getY() + " " + absolute.getZ());

		assertHead(helper, target, Kind.COMMAND, pos);
		assertLastMemorizedMessage(helper, target, 1, 3);
		helper.assertTrue(PlayerMemory.get(caller).points().isEmpty(), "the caller got a Point");
		List<Sent> toCaller = SentMessages.to(caller.getUUID());
		helper.assertFalse(toCaller.stream().anyMatch(s -> s.key().startsWith("respawn_memory.")), "the caller got a message of the mod");
		helper.assertTrue(toCaller.stream().anyMatch(s -> s.key().equals("commands.spawnpoint.success.single")), "the caller lost the vanilla feedback");
		TestPlayers.finish(helper, caller, target);
	}

	@GameTest
	public void eachPlayerHasTheirOwnMemory(GameTestHelper helper) {
		ServerPlayer alex = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		ServerPlayer steve = TestPlayers.join(helper, TestRules.NO_REPLACEMENT);
		BlockPos foot = new BlockPos(1, 1, 3);
		BlockPos head = TestBlocks.placeBed(helper, foot);

		TestBlocks.useBed(helper, alex, foot);

		assertHead(helper, alex, Kind.BED, head);
		helper.assertTrue(PlayerMemory.get(steve).points().isEmpty(), "another player's Memory changed");
		helper.assertFalse(SentMessages.to(steve.getUUID()).stream().anyMatch(s -> s.key().startsWith("respawn_memory.")), "another player got a message of the mod");
		TestPlayers.finish(helper, alex, steve);
	}

	private static void assertMemory(GameTestHelper helper, ServerPlayer player, BlockPos... relativeHeadsMostRecentFirst) {
		List<BlockPos> expected = java.util.Arrays.stream(relativeHeadsMostRecentFirst).map(helper::absolutePos).toList();
		List<BlockPos> actual = PlayerMemory.get(player).points().stream()
			.map(p -> new BlockPos(p.x(), p.y(), p.z()))
			.toList();
		helper.assertValueEqual(actual, expected, "Points of the Memory, most recent first");
	}

	private static List<Sent> forgottenMessages(ServerPlayer player) {
		return SentMessages.to(player.getUUID()).stream().filter(s -> s.key().equals("respawn_memory.point.forgotten")).toList();
	}

	static int memorizedMessages(ServerPlayer player) {
		return (int) SentMessages.to(player.getUUID()).stream().filter(s -> s.key().equals("respawn_memory.point.memorized")).count();
	}

	private static String translationKey(Object component) {
		return ((TranslatableContents) ((Component) component).getContents()).getKey();
	}
}
