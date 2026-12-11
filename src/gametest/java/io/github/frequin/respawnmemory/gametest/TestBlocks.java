package io.github.frequin.respawnmemory.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

/** Beds and respawn anchors for the tests: placing them and clicking them as a player. Positions are relative. */
public final class TestBlocks {

	private TestBlocks() {
	}

	/** Places a red bed whose foot is at {@code foot} and head one block north; returns the head. */
	public static BlockPos placeBed(GameTestHelper helper, BlockPos foot) {
		return placeBed(helper, foot, DyeColor.RED);
	}

	/** Places a bed of this colour whose foot is at {@code foot} and head one block north; returns the head. */
	public static BlockPos placeBed(GameTestHelper helper, BlockPos foot, DyeColor colour) {
		BlockState footState = Blocks.BED.pick(colour).defaultBlockState()
			.setValue(BedBlock.FACING, Direction.NORTH)
			.setValue(BedBlock.PART, BedPart.FOOT);
		BlockPos head = foot.north();
		helper.setBlock(foot, footState);
		helper.setBlock(head, footState.setValue(BedBlock.PART, BedPart.HEAD));
		return head;
	}

	/**
	 * Stands the player just south of the bed and clicks it. The tests run at noon ({@link TestDaytime}): the click sets
	 * the respawn point without sleeping.
	 */
	public static void useBed(GameTestHelper helper, ServerPlayer player, BlockPos foot) {
		standSouthOfAndClick(helper, player, foot);
	}

	public static void placeAnchor(GameTestHelper helper, BlockPos pos, int charge) {
		helper.setBlock(pos, Blocks.RESPAWN_ANCHOR.defaultBlockState().setValue(RespawnAnchorBlock.CHARGE, charge));
	}

	public static void placeChargedAnchor(GameTestHelper helper, BlockPos pos) {
		placeAnchor(helper, pos, 2);
	}

	/** Stands the player just south of the anchor and clicks it with an empty hand. */
	public static void useAnchor(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
		standSouthOfAndClick(helper, player, pos);
	}

	private static void standSouthOfAndClick(GameTestHelper helper, ServerPlayer player, BlockPos pos) {
		player.snapTo(helper.absoluteVec(new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 1.5)));
		helper.useBlock(pos, player);
	}
}
