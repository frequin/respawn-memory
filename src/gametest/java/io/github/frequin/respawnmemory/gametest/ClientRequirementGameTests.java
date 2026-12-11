package io.github.frequin.respawnmemory.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.PlainTextContents;

import io.github.frequin.respawnmemory.network.ClientRequirement;

/**
 * The mod is required on the client (docs/adr/0003-required-on-client.md). The decision is taken at the
 * configuration phase from the channels the client advertises; the real connection path (a modless
 * client) is checked by hand.
 */
public class ClientRequirementGameTests {

	@GameTest
	public void aClientWithoutTheModIsRefusedWithALiteralMessage(GameTestHelper helper) {
		Component refusal = ClientRequirement.refusal(channel -> false);

		helper.assertTrue(refusal != null, "a client without the handshake channel was not refused");
		// The modless client has no translations: the message must be plain text, not a translation key.
		helper.assertTrue(refusal.getContents() instanceof PlainTextContents, "refusal message is not literal text");
		helper.assertTrue(refusal.getSiblings().isEmpty(), "refusal message has non-literal parts");
		helper.assertTrue(refusal.getString().contains("Respawn Memory"), "refusal message does not name the mod");
		helper.succeed();
	}

	@GameTest
	public void aClientWithTheModIsAccepted(GameTestHelper helper) {
		Component refusal = ClientRequirement.refusal(channel -> channel.equals(ClientRequirement.Handshake.TYPE));

		helper.assertTrue(refusal == null, "a client with the handshake channel was refused");
		helper.succeed();
	}

}
