package io.github.frequin.respawnmemory;

import java.util.function.IntUnaryOperator;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

import io.github.frequin.respawnmemory.memory.Rules;

/**
 * The balancing gamerules (docs/adr/0001-gamerules-not-config-files.md): per world, set by an op in game, shown in
 * the "Player" category of the world creation screen.
 * <p>
 * Out-of-bounds values: {@code /gamerule} and the world creation screen refuse them (Fabric {@code range}); a value
 * that still gets in (edited save, another mod setting it directly) is brought back to the nearest bound when the save
 * is loaded (clamping codec) and whenever the rules are read ({@link #rules}).
 */
public final class RespawnMemoryGameRules {

	public static final GameRule<Integer> MEMORY_SIZE = GameRuleBuilder.forInteger(Rules.DEFAULT.memorySize())
		.category(GameRuleCategory.PLAYER)
		.range(Rules.MIN_MEMORY_SIZE, Rules.MAX_MEMORY_SIZE)
		.codec(clamping(Rules::clampMemorySize))
		.buildAndRegister(Identifier.fromNamespaceAndPath(RespawnMemory.MOD_ID, "memory_size"));

	public static final GameRule<Integer> REPLACE_RADIUS = GameRuleBuilder.forInteger(Rules.DEFAULT.replaceRadius())
		.category(GameRuleCategory.PLAYER)
		.range(Rules.MIN_REPLACE_RADIUS, Rules.MAX_REPLACE_RADIUS)
		.codec(clamping(Rules::clampReplaceRadius))
		.buildAndRegister(Identifier.fromNamespaceAndPath(RespawnMemory.MOD_ID, "replace_radius"));

	private RespawnMemoryGameRules() {
	}

	/** Registers the gamerules (loading the class is enough). */
	public static void register() {
	}

	/** The rules in force on this server, out-of-bounds values brought back to the nearest bound. */
	public static Rules rules(MinecraftServer server) {
		return Rules.clamped(server.getGameRules().get(MEMORY_SIZE), server.getGameRules().get(REPLACE_RADIUS));
	}

	private static Codec<Integer> clamping(IntUnaryOperator clamp) {
		return Codec.INT.xmap(clamp::applyAsInt, clamp::applyAsInt);
	}
}
