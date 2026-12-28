package me.whereareiam.tabster.command;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandWordTest {
	@Test
	void onlyAnArgumentHasAValue() {
		assertFalse(CommandWord.of("invite").argument());
		assertEquals(Optional.of("Alice"), CommandWord.argument("<player>", "Alice").value());
		assertEquals(Optional.empty(), CommandWord.anyValue("<player>", Set.of("all")).value());
	}

	@Test
	void anArgumentIsNoWordOfTheSameText() {
		assertTrue(CommandWord.argument("<player>", "Alice").argument());
		assertNotEquals(CommandWord.of("<player>"), CommandWord.anyValue("<player>", Set.of()));
	}
}
