package me.whereareiam.tabster.common.reach;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.group.model.CommandGroup;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * How far a command reaches into one group. Two that go on alike are equal, whatever words led to them.
 */
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class GroupReach {
	private final boolean listed;
	// What the group lists and the words so far may still come to; none once they came to one.
	private final Set<CommandRule> commands;
	// What it leaves out and the words so far may still come to.
	private final Set<CommandRule> except;

	/**
	 * Begins before a command's first word.
	 *
	 * @param group the group
	 * @return the reach into it
	 */
	public static @NotNull GroupReach into(@NotNull CommandGroup group) {
		return new GroupReach(false, rules(group.commands()), rules(group.except()));
	}

	/**
	 * Reads the next word; empty when nothing the group lists begins with the words so far.
	 */
	@NotNull Optional<GroupReach> then(@NotNull String word) {
		Set<CommandRule> exceptAfter = after(except, word);
		if (exceptAfter.stream().anyMatch(CommandRule::complete)) return Optional.empty();
		if (listed) return Optional.of(new GroupReach(true, Set.of(), exceptAfter));

		Set<CommandRule> commandsAfter = after(commands, word);
		if (commandsAfter.isEmpty()) return Optional.empty();
		if (commandsAfter.stream().anyMatch(CommandRule::complete)) return Optional.of(new GroupReach(true, Set.of(), exceptAfter));

		return Optional.of(new GroupReach(false, commandsAfter, exceptAfter));
	}

	/**
	 * Tells whether the group lists the words so far.
	 */
	boolean allows() {
		return listed;
	}

	/**
	 * Tells whether the group lists the words so far with everything below them.
	 */
	boolean allowsAll() {
		return listed && except.isEmpty();
	}

	private static Set<CommandRule> rules(Collection<String> commands) {
		return commands.stream().map(CommandRule::of).collect(Collectors.toUnmodifiableSet());
	}

	private static Set<CommandRule> after(Set<CommandRule> rules, String word) {
		return rules.stream().flatMap(rule -> rule.after(word).stream()).collect(Collectors.toUnmodifiableSet());
	}
}
