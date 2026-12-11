package io.github.frequin.respawnmemory.gametest.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.server.level.ServerPlayer;

import io.github.frequin.respawnmemory.PointDefinitions;
import io.github.frequin.respawnmemory.gametest.TestRules;
import io.github.frequin.respawnmemory.memory.Rules;

/** Lets a test force the creation rules for one player (see {@link TestRules}). */
@Mixin(PointDefinitions.class)
public abstract class PointDefinitionsRulesMixin {

	@Inject(method = "rules", at = @At("HEAD"), cancellable = true, remap = false)
	private static void respawnMemoryTest$forcedRules(ServerPlayer player, CallbackInfoReturnable<Rules> cir) {
		Rules forced = TestRules.current(player);
		if (forced != null) {
			cir.setReturnValue(forced);
		}
	}
}
