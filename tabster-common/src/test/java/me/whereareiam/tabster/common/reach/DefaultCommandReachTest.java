package me.whereareiam.tabster.common.reach;

import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.group.model.CommandGroup;
import org.junit.jupiter.api.Test;

import java.util.List;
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

	// The filtered tree of a player ends only since reaches that go on alike are equal.
	@Test
	void reachesThatGoOnAlikeAreEqual() {
		CommandReach reach = reach(group("execute"), except(group("crew"), "crew admin"));

		assertEquals(read(reach, "execute as"), read(reach, "execute as <targets> as <targets>"));
		assertEquals(read(reach, "crew invite"), read(reach, "execute"));
	}

	private static CommandReach reach(CommandGroup... groups) {
		return new DefaultCommandReach(Stream.of(groups).map(GroupReach::into).toList());
	}

	private static CommandGroup group(String... commands) {
		return CommandGroup.builder().id("group").commands(List.of(commands)).build();
	}

	private static CommandGroup except(CommandGroup group, String... except) {
		return CommandGroup.builder().id(group.id()).commands(group.commands()).except(List.of(except)).build();
	}

	private static CommandReach read(CommandReach from, String words) {
		CommandReach reach = from;
		for (String word : words.split(" ")) reach = reach.then(word);

		return reach;
	}
}
