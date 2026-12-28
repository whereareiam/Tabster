package me.whereareiam.tabster.common.reach;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The reach into several groups together: what one of them allows, only a group that blocks it takes away.
 */
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class DefaultCommandReach implements CommandReach {
	private static final DefaultCommandReach NOWHERE = new DefaultCommandReach(Set.of(), RuleProgress.start(Set.of()));

	private final Set<GroupReach> groups;
	private final RuleProgress blocked;

	/**
	 * Begins before a command's first word.
	 *
	 * @param groups what each of a player's groups lists
	 * @return the reach into all of them
	 */
	public static @NotNull DefaultCommandReach into(@NotNull Collection<CommandRules> groups) {
		return joined(
				groups.stream().map(GroupReach::into).collect(Collectors.toUnmodifiableSet()),
				RuleProgress.start(groups.stream().flatMap(group -> group.blocked().stream()).collect(Collectors.toUnmodifiableSet()))
		);
	}

	/**
	 * Returns the reach of a player who may use nothing.
	 *
	 * @return the reach into no group
	 */
	public static @NotNull DefaultCommandReach nowhere() {
		return NOWHERE;
	}

	@Override
	public @NotNull CommandReach then(@NotNull CommandWord word) {
		return joined(
				groups.stream().flatMap(group -> group.then(word).stream()).collect(Collectors.toUnmodifiableSet()),
				blocked.surely(word)
		);
	}

	@Override
	public boolean allows() {
		return groups.stream().anyMatch(GroupReach::allows);
	}

	@Override
	public boolean leadsOn() {
		return !groups.isEmpty();
	}

	@Override
	public boolean shows() {
		return groups.stream().anyMatch(GroupReach::shows);
	}

	@Override
	public boolean allowsAll() {
		return !blocked.leadsOn() && groups.stream().anyMatch(GroupReach::allowsAll);
	}

	@Override
	public boolean dependsOnValue(@NotNull CommandWord argument) {
		return blocked.dependsOnValue(argument) || groups.stream().anyMatch(group -> group.dependsOnValue(argument));
	}

	// Reaches that go on alike have to be equal, so what no longer makes a difference is left out.
	private static DefaultCommandReach joined(Set<GroupReach> groups, RuleProgress blocked) {
		if (groups.isEmpty() || blocked.reached()) return NOWHERE;

		return new DefaultCommandReach(groups.stream().filter(GroupReach::showsAll).findAny().map(Set::of).orElse(groups), blocked);
	}
}
