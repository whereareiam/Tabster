package me.whereareiam.tabster.adapter.brigadier;

import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.reach.CommandRules;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TypedCommandTest {
	@Test
	void onlyWhatIsListedIsAllowed() {
		assertTrue(allowed("crew invite Alice", "crew invite"));
		assertFalse(allowed("crew admin reload", "crew invite"));
		assertFalse(allowed("crew", "crew invite"));
		assertTrue(allowed("crew admin reload", "crew"));
	}

	@Test
	void anArgumentIsListedByItsNameOrItsValue() {
		assertTrue(allowed("msg hello there", "msg <text>"));
		assertTrue(allowed("mode survival", "mode survival"));
		assertFalse(allowed("mode creative", "mode survival"));
	}

	@Test
	void aBlockedValueIsBlockedInsideAnotherCommandToo() {
		CommandReach reach = Trees.reach(CommandRules.builder().commands(Trees.rules("*")).blocked(Trees.rules("mode creative")));

		assertTrue(allowed("mode survival", reach));
		assertFalse(allowed("mode creative", reach));
		assertFalse(allowed("execute as 1 run mode creative", reach));
	}

	@Test
	void anAliasIsListedOnItsOwn() {
		assertTrue(allowed("tell hello", "tell"));
		assertFalse(allowed("tell hello", "msg"));
		assertFalse(allowed("msg hello", "tell"));
	}

	@Test
	void aCommandInsideAnotherIsListedItself() {
		assertFalse(allowed("execute run crew", "execute"));
		assertFalse(allowed("execute as 1 as 2 run crew", "execute"));
		assertTrue(allowed("execute as 1 as 2 run crew", "execute", "crew"));
		assertFalse(allowed("execute run crew", "crew"));
		assertFalse(allowed("execute run nonsense", "execute"));
	}

	@Test
	void aCommandThereIsNotIsAnsweredLikeAHiddenOne() {
		assertFalse(allowed("nonsense", "crew"));
		assertFalse(allowed("stop", "crew"));
		assertFalse(allowed("", "crew"));
	}

	@Test
	void whoMayUseEverythingHearsFromTheServerWhatIsWrong() {
		assertTrue(allowed("nonsense", "*"));
		assertTrue(allowed("crew nonsense", "*"));
	}

	private static boolean allowed(String typed, String... listed) {
		return allowed(typed, Trees.listing(listed));
	}

	private static boolean allowed(String typed, CommandReach reach) {
		return TypedCommand.of(Trees.server().parse(typed, false), reach).allowed();
	}
}
