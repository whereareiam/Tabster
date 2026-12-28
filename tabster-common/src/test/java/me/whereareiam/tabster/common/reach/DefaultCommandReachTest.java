package me.whereareiam.tabster.common.reach;

import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.command.CommandWord;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultCommandReachTest {
	@Test
	void aListedCommandIsAllowedWithEverythingBelowIt() {
		CommandReach crew = read(reach(group("crew")), "crew");

		assertTrue(crew.allows());
		assertTrue(crew.allowsAll());
		assertTrue(read(crew, "invite <player>").allows());
	}

	@Test
	void aCommandNoGroupListsLeadsNowhere() {
		CommandReach reach = reach(group("crew"));

		assertFalse(read(reach, "home").leadsOn());
		assertFalse(read(reach, "crews").leadsOn());
		assertFalse(read(reach(), "crew").leadsOn());
	}

	@Test
	void aListedSubcommandShowsItsCommandWithoutAllowingIt() {
		CommandReach crew = read(reach(group("crew invite")), "crew");

		assertTrue(crew.leadsOn());
		assertFalse(crew.allows());
		assertTrue(read(crew, "invite").allows());
		assertFalse(read(crew, "admin").leadsOn());
	}

	@Test
	void aStarIsAnyOneWord() {
		assertTrue(read(reach(group("*")), "anything at all").allowsAll());

		CommandReach crew = read(reach(group("crew * kick")), "crew <crew>");
		assertTrue(read(crew, "kick").allows());
		assertFalse(read(crew, "disband").leadsOn());
	}

	@Test
	void whatAGroupLeavesOutIsNotAllowedAndTheRestIs() {
		CommandReach crew = read(reach(except(group("crew"), "crew admin")), "crew");

		assertTrue(crew.allows());
		assertFalse(crew.allowsAll());
		assertFalse(read(crew, "admin").leadsOn());
		assertFalse(read(crew, "admin reload").leadsOn());
		assertTrue(read(crew, "invite").allowsAll());
	}

	@Test
	void aCommandCanBeListedWithNothingBelowIt() {
		CommandReach crew = read(reach(except(group("crew"), "crew *")), "crew");

		assertTrue(crew.allows());
		assertFalse(read(crew, "invite").leadsOn());
	}

	@Test
	void whatOneGroupLeavesOutAnotherMayList() {
		CommandReach reach = reach(except(group("crew"), "crew admin"), group("crew admin"));

		assertTrue(read(reach, "crew admin reload").allows());
	}

	@Test
	void theSlashAndSpacesOfAListedCommandDoNotMatter() {
		assertTrue(read(reach(group(" /crew   invite ")), "crew invite").allows());
	}

	@Test
	void anUnlistedCommandWorksWithoutBeingShown() {
		CommandReach reach = reach(lists().command(CommandRule.of("co")).unlisted(rules("co lookup", "h")).build());

		assertTrue(read(reach, "co").shows());
		assertTrue(read(reach, "co lookup").allows());
		assertFalse(read(reach, "co lookup").shows());
		assertTrue(read(reach, "h").allows());
		assertFalse(read(reach, "h").shows());
	}

	@Test
	void whatOneGroupHidesAnotherMayShow() {
		CommandReach reach = reach(lists().unlisted(rules("help")).build(), group("help"));

		assertTrue(read(reach, "help").shows());
	}

	@Test
	void aBlockedCommandIsTakenFromEveryGroup() {
		CommandReach reach = reach(group("*"), lists().blocked(rules("home delete")).build());

		assertTrue(read(reach, "home").allows());
		assertFalse(read(reach, "home").allowsAll());
		assertFalse(read(reach, "home delete").leadsOn());
		assertFalse(read(reach, "home delete").shows());
		assertTrue(read(reach, "home list").allowsAll());
	}

	@Test
	void aBlockedCommandIsAlsoTakenByItsFullName() {
		CommandReach reach = reach(group("*"), lists().blocked(rules("kill", "give * tnt")).build());

		assertFalse(read(reach, "minecraft:kill").leadsOn());
		assertFalse(reach.then(CommandWord.of("give")).then(CommandWord.of("Alice"))
				.then(CommandWord.argument("<item>", "minecraft:tnt")).leadsOn());

		// Listing a command does not list its other name.
		assertFalse(read(reach(group("kill")), "minecraft:kill").leadsOn());
	}

	@Test
	void oneValueOfAnArgumentCanBeListedApart() {
		CommandRules gamemodes = lists().command(CommandRule.of("gamemode")).blocked(rules("gamemode creative")).build();
		CommandReach gamemode = read(reach(gamemodes), "gamemode");
		CommandWord mode = CommandWord.anyValue("<mode>", Set.of());

		assertTrue(gamemode.dependsOnValue(mode));
		assertTrue(gamemode.then(mode).shows());
		assertFalse(gamemode.then(CommandWord.argument("<mode>", "Creative")).allows());
		assertTrue(gamemode.then(CommandWord.argument("<mode>", "survival")).allows());

		CommandReach only = read(reach(group("gamemode survival")), "gamemode");
		assertTrue(only.then(mode).shows());
		assertFalse(only.then(CommandWord.argument("<mode>", "creative")).leadsOn());
	}

	@Test
	void aValueThatIsUnlistedHidesOnlyItself() {
		CommandRules gamemodes = lists().command(CommandRule.of("gamemode")).unlisted(rules("gamemode spectator")).build();
		CommandReach mode = read(reach(gamemodes), "gamemode");

		assertTrue(mode.then(CommandWord.anyValue("<mode>", Set.of())).shows());
		assertTrue(mode.then(CommandWord.argument("<mode>", "spectator")).allows());
		assertFalse(mode.then(CommandWord.argument("<mode>", "spectator")).shows());
	}

	@Test
	void aSubcommandThereIsIsNoValue() {
		CommandReach crew = read(reach(group("crew invite")), "crew");

		assertFalse(crew.then(CommandWord.anyValue("<player>", Set.of("invite"))).leadsOn());
		assertFalse(crew.dependsOnValue(CommandWord.anyValue("<player>", Set.of("invite"))));
	}

	// The filtered tree of a player ends only since reaches that go on alike are equal.
	@Test
	void reachesThatGoOnAlikeAreEqual() {
		CommandReach reach = reach(group("execute"), except(group("crew"), "crew admin"));

		assertEquals(read(reach, "execute as"), read(reach, "execute as <targets> as <targets>"));
		assertEquals(read(reach, "crew invite"), read(reach, "execute"));
	}

	private static CommandReach reach(CommandRules... groups) {
		return DefaultCommandReach.into(List.of(groups));
	}

	private static CommandRules.CommandRulesBuilder lists() {
		return CommandRules.builder();
	}

	private static CommandRules group(String... commands) {
		return lists().commands(rules(commands)).build();
	}

	private static CommandRules except(CommandRules group, String... except) {
		return group.toBuilder().except(rules(except)).build();
	}

	private static List<CommandRule> rules(String... commands) {
		return Stream.of(commands).map(CommandRule::of).toList();
	}

	// A word in angle brackets is an argument, given some value.
	private static CommandReach read(CommandReach from, String words) {
		CommandReach reach = from;
		for (String word : words.split(" "))
			reach = reach.then(word.startsWith("<") ? CommandWord.argument(word, "value") : CommandWord.of(word));

		return reach;
	}
}
