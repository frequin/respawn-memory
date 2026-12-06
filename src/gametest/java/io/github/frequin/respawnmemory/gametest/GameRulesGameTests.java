package io.github.frequin.respawnmemory.gametest;

import java.util.List;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRules;

import io.github.frequin.respawnmemory.PlayerMemory;
import io.github.frequin.respawnmemory.PointDefinitions;
import io.github.frequin.respawnmemory.RespawnMemoryGameRules;
import io.github.frequin.respawnmemory.gametest.SentMessages.Sent;
import io.github.frequin.respawnmemory.memory.Point;
import io.github.frequin.respawnmemory.memory.Rules;

/**
 * Gamerules {@code respawn_memory:memory_size} and {@code respawn_memory:replace_radius} (issue #4, spec section 4,
 * acceptance criteria 12 and 13).
 * <p>
 * The gamerules are server-wide, so these tests run in a batch of their own ({@link #ENVIRONMENT}, which also starts
 * them from the mod defaults and puts the previous values back afterwards). Within the batch, each test sets the
 * gamerules, acts and restores them in its own test function, which runs to its end before the next test starts.
 */
public class GameRulesGameTests {

	/** Test environment of the gamerule tests ({@code data/respawn_memory-gametest/test_environment/gamerules.json}). */
	private static final String ENVIRONMENT = "respawn_memory-gametest:gamerules";

	private static GameRules gameRules(GameTestHelper helper) {
		return helper.getLevel().getServer().getGameRules();
	}

	private static <T> void set(GameTestHelper helper, GameRule<T> rule, T value) {
		MinecraftServer server = helper.getLevel().getServer();
		server.getGameRules().set(rule, value, server);
	}

	private static void restoreDefaults(GameTestHelper helper) {
		set(helper, RespawnMemoryGameRules.MEMORY_SIZE, RespawnMemoryGameRules.MEMORY_SIZE.defaultValue());
		set(helper, RespawnMemoryGameRules.REPLACE_RADIUS, RespawnMemoryGameRules.REPLACE_RADIUS.defaultValue());
	}

	private static List<Sent> sent(ServerPlayer player, String key) {
		return SentMessages.to(player.getUUID()).stream().filter(s -> s.key().equals(key)).toList();
	}

	private static List<BlockPos> memory(ServerPlayer player) {
		return PlayerMemory.get(player).points().stream().map(Point::place).map(p -> new BlockPos(p.x(), p.y(), p.z())).toList();
	}

	@GameTest(environment = ENVIRONMENT)
	public void theGamerulesAreRegisteredInThePlayerCategoryWithTheModDefaults(GameTestHelper helper) {
		List<GameRule<?>> available = gameRules(helper).availableRules().toList();
		helper.assertTrue(available.contains(RespawnMemoryGameRules.MEMORY_SIZE), "memory_size is not offered");
		helper.assertTrue(available.contains(RespawnMemoryGameRules.REPLACE_RADIUS), "replace_radius is not offered");
		helper.assertValueEqual(RespawnMemoryGameRules.MEMORY_SIZE.id(), "respawn_memory:memory_size", "memory_size id");
		helper.assertValueEqual(RespawnMemoryGameRules.REPLACE_RADIUS.id(), "respawn_memory:replace_radius", "replace_radius id");
		helper.assertValueEqual(RespawnMemoryGameRules.MEMORY_SIZE.category(), GameRuleCategory.PLAYER, "memory_size category");
		helper.assertValueEqual(RespawnMemoryGameRules.REPLACE_RADIUS.category(), GameRuleCategory.PLAYER, "replace_radius category");
		helper.assertValueEqual(RespawnMemoryGameRules.MEMORY_SIZE.defaultValue(), 3, "memory_size default");
		helper.assertValueEqual(RespawnMemoryGameRules.REPLACE_RADIUS.defaultValue(), 256, "replace_radius default");
		helper.assertValueEqual(RespawnMemoryGameRules.MEMORY_SIZE.getDescriptionId(), "gamerule.respawn_memory.memory_size", "memory_size lang key");
		helper.assertValueEqual(RespawnMemoryGameRules.REPLACE_RADIUS.getDescriptionId(), "gamerule.respawn_memory.replace_radius", "replace_radius lang key");
		helper.succeed();
	}

	@GameTest(environment = ENVIRONMENT)
	public void theRulesInForceAreTheGamerules(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		try {
			set(helper, RespawnMemoryGameRules.MEMORY_SIZE, 5);
			set(helper, RespawnMemoryGameRules.REPLACE_RADIUS, 32);
			helper.assertValueEqual(PointDefinitions.rules(player), new Rules(5, 32), "rules in force");
		} finally {
			restoreDefaults(helper);
		}
		helper.assertValueEqual(PointDefinitions.rules(player), Rules.DEFAULT, "rules with the default gamerules");
		TestPlayers.finish(helper, player);
	}

	@GameTest(environment = ENVIRONMENT)
	public void outOfBoundsGamerulesAreBroughtBackToTheNearestBound(GameTestHelper helper) {
		MinecraftServer server = helper.getLevel().getServer();
		try {
			set(helper, RespawnMemoryGameRules.MEMORY_SIZE, 50);
			set(helper, RespawnMemoryGameRules.REPLACE_RADIUS, -1);
			helper.assertValueEqual(RespawnMemoryGameRules.rules(server), new Rules(9, 0), "rules above/below the bounds");
			set(helper, RespawnMemoryGameRules.MEMORY_SIZE, 0);
			set(helper, RespawnMemoryGameRules.REPLACE_RADIUS, 100_000);
			helper.assertValueEqual(RespawnMemoryGameRules.rules(server), new Rules(1, 4096), "rules below/above the bounds");
		} finally {
			restoreDefaults(helper);
		}
		helper.succeed();
	}

	@GameTest(environment = ENVIRONMENT)
	public void outOfBoundsValuesInASaveAreBroughtBackToTheNearestBound(GameTestHelper helper) {
		helper.assertValueEqual(RespawnMemoryGameRules.MEMORY_SIZE.valueCodec().parse(JsonOps.INSTANCE, new JsonPrimitive(50)).getOrThrow(), 9, "memory_size 50 loaded");
		helper.assertValueEqual(RespawnMemoryGameRules.MEMORY_SIZE.valueCodec().parse(JsonOps.INSTANCE, new JsonPrimitive(0)).getOrThrow(), 1, "memory_size 0 loaded");
		helper.assertValueEqual(RespawnMemoryGameRules.REPLACE_RADIUS.valueCodec().parse(JsonOps.INSTANCE, new JsonPrimitive(-3)).getOrThrow(), 0, "replace_radius -3 loaded");
		helper.assertValueEqual(RespawnMemoryGameRules.REPLACE_RADIUS.valueCodec().parse(JsonOps.INSTANCE, new JsonPrimitive(5000)).getOrThrow(), 4096, "replace_radius 5000 loaded");
		helper.assertValueEqual(RespawnMemoryGameRules.REPLACE_RADIUS.valueCodec().parse(JsonOps.INSTANCE, new JsonPrimitive(300)).getOrThrow(), 300, "replace_radius 300 loaded");
		helper.succeed();
	}

	/** Acceptance criterion 12. */
	@GameTest(environment = ENVIRONMENT)
	public void withRadiusZeroTwoNeighbouringBedsAreBothKeptAndReusingOneMakesNoDuplicate(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		BlockPos footA = new BlockPos(1, 1, 3);
		BlockPos footB = new BlockPos(3, 1, 3);
		BlockPos headA = helper.absolutePos(TestBlocks.placeBed(helper, footA));
		BlockPos headB = helper.absolutePos(TestBlocks.placeBed(helper, footB));
		try {
			set(helper, RespawnMemoryGameRules.REPLACE_RADIUS, 0);

			TestBlocks.useBed(helper, player, footA);
			TestBlocks.useBed(helper, player, footB);
			helper.assertValueEqual(memory(player), List.of(headB, headA), "both neighbouring beds are remembered");

			TestBlocks.useBed(helper, player, footB);
			helper.assertValueEqual(memory(player), List.of(headB, headA), "reusing the same bed");
			TestBlocks.useBed(helper, player, footA);
			helper.assertValueEqual(memory(player), List.of(headA, headB), "reusing the older bed");
		} finally {
			restoreDefaults(helper);
		}
		helper.assertTrue(sent(player, "respawn_memory.point.replaced.bed").isEmpty(), "a bed was replaced with radius 0");
		helper.assertTrue(sent(player, "respawn_memory.point.forgotten").isEmpty(), "a Point was forgotten");
		TestPlayers.finish(helper, player);
	}

	/**
	 * Acceptance criterion 13: memory_size 3 to 1, the Points stay until the next bed, which forgets the two oldest with
	 * two messages. "Two" holds when that next bed is the most recent one (C) used again; a new bed forgets all three
	 * (see the next test).
	 */
	@GameTest(environment = ENVIRONMENT)
	public void loweringTheMemorySizeKeepsTheExtraPointsUntilTheNextBedThenForgetsTheOldestFirst(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		BlockPos[] heads = placeBedsAndLowerMemorySizeTo1(helper, player);
		try {
			helper.assertValueEqual(memory(player), List.of(heads[2], heads[1], heads[0]), "Points kept after lowering memory_size");
			helper.assertTrue(sent(player, "respawn_memory.point.forgotten").isEmpty(), "lowering memory_size forgot a Point at once");

			TestBlocks.useBed(helper, player, FEET[2]);
		} finally {
			restoreDefaults(helper);
		}
		helper.assertValueEqual(memory(player), List.of(heads[2]), "Memory after the next bed");
		assertForgotten(helper, player, heads[0], heads[1]);
		helper.assertValueEqual(sent(player, "respawn_memory.point.memorized").getLast().args(), List.<Object>of(1, 1), "'Respawn point memorized' shows (n/memory_size)");
		TestPlayers.finish(helper, player);
	}

	@GameTest(environment = ENVIRONMENT)
	public void afterLoweringTheMemorySizeANewBedForgetsEveryExtraPointOldestFirst(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		BlockPos[] heads = placeBedsAndLowerMemorySizeTo1(helper, player);
		try {
			TestBlocks.useBed(helper, player, FEET[3]);
		} finally {
			restoreDefaults(helper);
		}
		helper.assertValueEqual(memory(player), List.of(heads[3]), "Memory after the new bed");
		assertForgotten(helper, player, heads[0], heads[1], heads[2]);
		helper.assertValueEqual(sent(player, "respawn_memory.point.memorized").getLast().args(), List.<Object>of(1, 1), "'Respawn point memorized' shows (n/memory_size)");
		TestPlayers.finish(helper, player);
	}

	private static final BlockPos[] FEET = { new BlockPos(0, 1, 3), new BlockPos(2, 1, 3), new BlockPos(4, 1, 3), new BlockPos(6, 1, 3) };

	/**
	 * Places four neighbouring beds, uses the first three with radius 0 and memory_size 3, then sets memory_size to 1.
	 * Returns the absolute heads. The caller restores the gamerules.
	 */
	private static BlockPos[] placeBedsAndLowerMemorySizeTo1(GameTestHelper helper, ServerPlayer player) {
		BlockPos[] heads = new BlockPos[FEET.length];
		for (int i = 0; i < FEET.length; i++) {
			heads[i] = helper.absolutePos(TestBlocks.placeBed(helper, FEET[i]));
		}
		set(helper, RespawnMemoryGameRules.REPLACE_RADIUS, 0);
		for (int i = 0; i < 3; i++) {
			TestBlocks.useBed(helper, player, FEET[i]);
		}
		set(helper, RespawnMemoryGameRules.MEMORY_SIZE, 1);
		return heads;
	}

	private static void assertForgotten(GameTestHelper helper, ServerPlayer player, BlockPos... oldestFirst) {
		List<Sent> forgotten = sent(player, "respawn_memory.point.forgotten");
		helper.assertValueEqual(forgotten.size(), oldestFirst.length, "'Point forgotten' messages");
		for (int i = 0; i < oldestFirst.length; i++) {
			BlockPos head = oldestFirst[i];
			helper.assertValueEqual(forgotten.get(i).args().subList(1, 4), List.<Object>of(head.getX(), head.getY(), head.getZ()), "forgotten Point #" + (i + 1) + ", oldest first");
		}
	}

	@GameTest(environment = ENVIRONMENT)
	public void raisingTheMemorySizeLetsTheMemoryGrowFromTheNextBed(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		BlockPos[] feet = { new BlockPos(0, 1, 3), new BlockPos(2, 1, 3), new BlockPos(4, 1, 3), new BlockPos(6, 1, 3) };
		BlockPos[] heads = new BlockPos[feet.length];
		for (int i = 0; i < feet.length; i++) {
			heads[i] = helper.absolutePos(TestBlocks.placeBed(helper, feet[i]));
		}
		try {
			set(helper, RespawnMemoryGameRules.REPLACE_RADIUS, 0);
			for (int i = 0; i < 3; i++) {
				TestBlocks.useBed(helper, player, feet[i]);
			}
			set(helper, RespawnMemoryGameRules.MEMORY_SIZE, 5);

			TestBlocks.useBed(helper, player, feet[3]);
		} finally {
			restoreDefaults(helper);
		}
		helper.assertValueEqual(memory(player), List.of(heads[3], heads[2], heads[1], heads[0]), "Memory after the next bed");
		helper.assertTrue(sent(player, "respawn_memory.point.forgotten").isEmpty(), "a Point was forgotten");
		helper.assertValueEqual(sent(player, "respawn_memory.point.memorized").getLast().args(), List.<Object>of(4, 5), "'Respawn point memorized' shows (n/memory_size)");
		TestPlayers.finish(helper, player);
	}

	@GameTest(environment = ENVIRONMENT)
	public void aLargerRadiusAppliesToTheNextBedOnlyWithoutMergingRememberedPoints(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		BlockPos[] feet = { new BlockPos(0, 1, 3), new BlockPos(2, 1, 3), new BlockPos(4, 1, 3) };
		BlockPos[] heads = new BlockPos[feet.length];
		for (int i = 0; i < feet.length; i++) {
			heads[i] = helper.absolutePos(TestBlocks.placeBed(helper, feet[i]));
		}
		try {
			set(helper, RespawnMemoryGameRules.REPLACE_RADIUS, 0);
			TestBlocks.useBed(helper, player, feet[0]);
			TestBlocks.useBed(helper, player, feet[1]);
			set(helper, RespawnMemoryGameRules.REPLACE_RADIUS, 256);
			helper.assertValueEqual(memory(player), List.of(heads[1], heads[0]), "remembered Points are not merged");

			TestBlocks.useBed(helper, player, feet[2]);
		} finally {
			restoreDefaults(helper);
		}
		helper.assertValueEqual(memory(player), List.of(heads[2]), "the next bed replaces both");
		helper.assertValueEqual(sent(player, "respawn_memory.point.replaced.bed").size(), 2, "'Respawn point moved' messages");
		TestPlayers.finish(helper, player);
	}
}
