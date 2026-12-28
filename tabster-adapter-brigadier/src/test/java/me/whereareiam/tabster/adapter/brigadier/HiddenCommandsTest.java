package me.whereareiam.tabster.adapter.brigadier;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HiddenCommandsTest {
	@Test
	void whatTheServerAllowsAndNoGroupListsIsHidden() {
		assertEquals(List.of("crew admin", "execute", "mode", "msg", "tell"), hidden(false, "crew invite"));
		assertEquals(List.of("crew admin", "execute", "mode", "msg", "stop", "tell"), hidden(true, "crew invite"));
	}

	@Test
	void nothingIsHiddenFromWhoMayUseEverything() {
		assertEquals(List.of(), hidden(true, "*"));
	}

	private static List<String> hidden(boolean operator, String... listed) {
		return HiddenCommands.of(Trees.server().getRoot(), operator, Trees.listing(listed));
	}
}
