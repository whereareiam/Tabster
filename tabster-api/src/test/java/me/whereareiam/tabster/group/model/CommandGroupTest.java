package me.whereareiam.tabster.group.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class CommandGroupTest {
	@Test
	void aGroupIsGivenByItsPermission() {
		assertEquals("tabster.group.builder", CommandGroup.builder().id("builder").build().permission());
	}

	@Test
	void aGroupSaysNothingUntilToldTo() {
		CommandGroup group = CommandGroup.builder().id("builder").build();

		assertFalse(group.everyone());
		assertEquals(List.of(), group.commands());
	}
}
