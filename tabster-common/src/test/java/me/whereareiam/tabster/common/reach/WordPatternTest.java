package me.whereareiam.tabster.common.reach;

import me.whereareiam.tabster.command.CommandWord;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WordPatternTest {
	@Test
	void aStarStandsForAnyPartOfAWord() {
		assertTrue(WordPattern.of("survival-*").fits("survival-test-1"));
		assertFalse(WordPattern.of("survival-test-*").fits("survival-1"));
		assertTrue(WordPattern.of("*claim*").fits("unclaim"));
		assertFalse(WordPattern.of("a.c").fits("abc"));
	}

	@Test
	void anyOfTheAlternativesFitsInAnyCase() {
		assertTrue(WordPattern.of("inspect|lookup*").fits("LookupAll"));
		assertFalse(WordPattern.of("inspect|lookup*").fits("inspector"));
	}

	@Test
	void anExpressionFitsTheWholeWord() {
		assertTrue(WordPattern.expression("is(land)?").fits("island"));
		assertFalse(WordPattern.expression("is(land)?").fits("islands"));
	}

	@Test
	void anArgumentIsMeantByItsNameOrItsValue() {
		CommandWord alice = CommandWord.argument("<player>", "Alice");

		assertEquals(WordPattern.Match.YES, WordPattern.of("<player>").match(alice));
		assertEquals(WordPattern.Match.YES, WordPattern.of("al*").match(alice));
		assertEquals(WordPattern.Match.NO, WordPattern.of("player").match(alice));
		assertEquals(WordPattern.Match.NO, WordPattern.of("<player>").match(CommandWord.argument("<text>", "<player>")));
	}

	@Test
	void whatAValueDecidesIsOpenUntilItIsTyped() {
		CommandWord player = CommandWord.anyValue("<player>", Set.of("invite"));

		assertEquals(WordPattern.Match.MAYBE, WordPattern.of("Alice").match(player));
		assertEquals(WordPattern.Match.YES, WordPattern.of("*").match(player));
		assertEquals(WordPattern.Match.NO, WordPattern.of("invite").match(player));
	}

	@Test
	void aPatternWithNothingInItIsRefused() {
		assertThrows(IllegalArgumentException.class, () -> WordPattern.of("inspect|"));
		assertThrows(IllegalArgumentException.class, () -> WordPattern.expression("is(land"));
	}
}
