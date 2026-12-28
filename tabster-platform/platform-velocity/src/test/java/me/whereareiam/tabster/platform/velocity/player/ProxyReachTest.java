package me.whereareiam.tabster.platform.velocity.player;

import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.command.CommandWord;
import me.whereareiam.tabster.common.reach.CommandRule;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.common.reach.DefaultCommandReach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProxyReachTest {
	private static final Set<String> OWN = Set.of("server", "glist");

	@Test
	void theProxysOwnCommandsAreFiltered() {
		CommandReach reach = having("server");

		assertTrue(reach.then(CommandWord.of("server")).allows());
		assertFalse(reach.then(CommandWord.of("glist")).allows());
		assertFalse(reach.then(CommandWord.of("glist")).leadsOn());
	}

	@Test
	void aServersCommandsAreNot() {
		CommandReach gamemode = having("server").then(CommandWord.of("gamemode"));

		assertTrue(gamemode.allowsAll());
		assertTrue(gamemode.shows());
	}

	@Test
	void theSameGroupsReachEquallyFar() {
		assertEquals(having("server"), having("server"));
		assertNotEquals(having("server"), having("glist"));
	}

	private static CommandReach having(String command) {
		CommandRules rules = CommandRules.builder().commands(List.of(CommandRule.of(command))).build();

		return new ProxyReach(DefaultCommandReach.into(List.of(rules)), OWN::contains);
	}
}
