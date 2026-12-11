package io.github.frequin.respawnmemory.gametest;

import java.util.UUID;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import io.github.frequin.respawnmemory.PlayerMemory;
import io.github.frequin.respawnmemory.memory.Memory;

/** The Memory survives death and disconnection (issue #1). */
public class MemoryPersistenceGameTests {

	private static Memory twoBeds(GameTestHelper helper, ServerPlayer player) {
		TestRules.use(player, TestRules.NO_REPLACEMENT);
		BlockPos first = new BlockPos(1, 1, 3);
		BlockPos second = new BlockPos(4, 1, 3);
		TestBlocks.placeBed(helper, first);
		TestBlocks.placeBed(helper, second);
		TestBlocks.useBed(helper, player, first);
		TestBlocks.useBed(helper, player, second);
		TestRules.clear(player);
		Memory memory = PlayerMemory.get(player);
		helper.assertValueEqual(memory.points().size(), 2, "Points in the Memory");
		return memory;
	}

	@GameTest
	public void theMemorySurvivesSeveralDeathsUnchanged(GameTestHelper helper) {
		ServerPlayer player = TestPlayers.join(helper);
		Memory memory = twoBeds(helper, player);
		int memorizedBefore = PointCreationGameTests.memorizedMessages(player);

		for (int death = 0; death < 3; death++) {
			player.kill(helper.getLevel());
			player = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
		}

		helper.assertValueEqual(PlayerMemory.get(player), memory, "Memory after three deaths");
		helper.assertValueEqual(PointCreationGameTests.memorizedMessages(player), memorizedBefore, "'Respawn point memorized' messages");
		TestPlayers.leave(helper, player);
		helper.succeed();
	}

	@GameTest
	public void theMemorySurvivesDisconnection(GameTestHelper helper) {
		UUID id = UUID.randomUUID();
		ServerPlayer player = TestPlayers.join(helper, id);
		Memory memory = twoBeds(helper, player);

		TestPlayers.leave(helper, player);
		ServerPlayer back = TestPlayers.join(helper, id);

		helper.assertValueEqual(PlayerMemory.get(back), memory, "Memory after reconnecting");
		TestPlayers.leave(helper, back);
		helper.succeed();
	}
}
