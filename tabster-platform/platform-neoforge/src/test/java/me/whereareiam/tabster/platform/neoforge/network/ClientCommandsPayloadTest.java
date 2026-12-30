package me.whereareiam.tabster.platform.neoforge.network;

import io.netty.buffer.Unpooled;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.command.CommandWord;
import me.whereareiam.tabster.common.reach.CommandRule;
import me.whereareiam.tabster.common.reach.CommandRules;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientCommandsPayloadTest {
	@Test
	void roundTripsRulesAndPreservesReach() {
		CommandRules everyone = CommandRules.builder()
				.command(CommandRule.of("help"))
				.command(CommandRule.of("flywheel backend"))
				.command(CommandRule.expression("guild.*"))
				.except(CommandRule.of("flywheel debug"))
				.unlisted(CommandRule.of("quiet"))
				.blocked(CommandRule.of("fzzy_config_*"))
				.build();

		ClientCommandsPayload original = new ClientCommandsPayload(List.of(everyone));
		FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
		ClientCommandsPayload.STREAM_CODEC.encode(buffer, original);
		ClientCommandsPayload decoded = ClientCommandsPayload.STREAM_CODEC.decode(buffer);

		assertEquals(original.groups(), decoded.groups());

		CommandReach reach = decoded.reach();
		assertTrue(reach.then(CommandWord.of("help")).allows());
		assertTrue(reach.then(CommandWord.of("guild")).allows());
		assertTrue(reach.then(CommandWord.of("flywheel")).then(CommandWord.of("backend")).allows());
		assertFalse(reach.then(CommandWord.of("flywheel")).then(CommandWord.of("debug")).allows());
		assertFalse(reach.then(CommandWord.of("quiet")).shows());
		assertTrue(reach.then(CommandWord.of("quiet")).allows());
		assertFalse(reach.then(CommandWord.of("fzzy_config_restart")).allows());
	}
}
