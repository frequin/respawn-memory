package io.github.frequin.respawnmemory.gametest.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.gametest.framework.GameTestServer;

import io.github.frequin.respawnmemory.gametest.TestHardcore;

/** Lets a test play in a hardcore world (see {@link TestHardcore}); the game test server overrides the flag to false. */
@Mixin(GameTestServer.class)
public abstract class GameTestServerHardcoreMixin {

	@Inject(method = "isHardcore", at = @At("HEAD"), cancellable = true)
	private void respawnMemoryTest$hardcore(CallbackInfoReturnable<Boolean> cir) {
		if (TestHardcore.isOn()) {
			cir.setReturnValue(true);
		}
	}
}
