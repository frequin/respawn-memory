package io.github.frequin.respawnmemory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.LevelData;

import io.github.frequin.respawnmemory.memory.Kind;
import io.github.frequin.respawnmemory.memory.Place;
import io.github.frequin.respawnmemory.memory.Point;

/** Translates between the pure {@link Point} and vanilla's respawn types. */
public final class Points {

	private Points() {
	}

	public static Point fromRespawnConfig(ServerPlayer.RespawnConfig config, Kind kind) {
		LevelData.RespawnData data = config.respawnData();
		BlockPos pos = data.pos();
		Place place = new Place(data.dimension().identifier().toString(), pos.getX(), pos.getY(), pos.getZ());
		return new Point(place, kind, data.yaw(), data.pitch(), config.forced());
	}

	public static ServerPlayer.RespawnConfig toRespawnConfig(Point point) {
		return new ServerPlayer.RespawnConfig(
			LevelData.RespawnData.of(dimension(point), blockPos(point), point.yaw(), point.pitch()),
			point.forced());
	}

	public static ResourceKey<Level> dimension(Point point) {
		return ResourceKey.create(Registries.DIMENSION, Identifier.parse(point.dimension()));
	}

	public static BlockPos blockPos(Point point) {
		return new BlockPos(point.x(), point.y(), point.z());
	}

	/**
	 * The kind of a Point defined with {@code config}, from the block at its position (see {@link #kindOf}). A missing
	 * dimension counts as command.
	 */
	public static Kind kindAt(MinecraftServer server, ServerPlayer.RespawnConfig config) {
		ServerLevel level = server.getLevel(config.respawnData().dimension());
		return level == null ? Kind.COMMAND : kindOf(level.getBlockState(config.respawnData().pos()));
	}

	/**
	 * The kind a block gives a Point (spec section 6): bed if {@code #minecraft:beds}, anchor if a respawn anchor, command
	 * otherwise. At respawn, also tells whether a bed or anchor Point still has its block.
	 */
	public static Kind kindOf(BlockState state) {
		if (state.is(BlockTags.BEDS)) {
			return Kind.BED;
		}
		if (state.is(Blocks.RESPAWN_ANCHOR)) {
			return Kind.ANCHOR;
		}
		return Kind.COMMAND;
	}
}
