package me.whereareiam.tabster.common.reach;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * How far the words of a command came along one list of rules. Two that go on alike are equal, whatever words led to them.
 */
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class RuleProgress {
	/** Whether the words came to the end of a rule, which holds for everything behind them as well. */
	@Getter
	private final boolean reached;
	// The rules the words may still come to; none once they came to one.
	private final Set<CommandRule> open;

	/**
	 * Begins before a command's first word.
	 */
	static @NotNull RuleProgress start(@NotNull Collection<CommandRule> rules) {
		return new RuleProgress(false, Set.copyOf(rules));
	}

	/**
	 * Reads the next word, following a rule whenever some value of an argument fits it.
	 */
	@NotNull RuleProgress possibly(@NotNull CommandWord word) {
		return follow(rule -> rule.match(word) != WordPattern.Match.NO);
	}

	/**
	 * Reads the next word, following a rule only when it fits whatever value an argument has.
	 */
	@NotNull RuleProgress surely(@NotNull CommandWord word) {
		return follow(rule -> rule.match(word) == WordPattern.Match.YES);
	}

	/**
	 * Reads the next word of what is taken away: as {@link #surely(CommandWord)}, but a rule for {@code kill} also takes
	 * {@code minecraft:kill}, by which a server lets the same command be run.
	 */
	@NotNull RuleProgress taking(@NotNull CommandWord word) {
		List<CommandWord> meant = Stream.concat(Stream.of(word), word.withoutNamespace().stream()).toList();

		return follow(rule -> meant.stream().anyMatch(name -> rule.match(name) == WordPattern.Match.YES));
	}

	/**
	 * Tells whether the words came to a rule or may still do.
	 */
	boolean leadsOn() {
		return reached || !open.isEmpty();
	}

	/**
	 * Tells whether a rule fits some values of an argument and not others.
	 */
	boolean dependsOnValue(@NotNull CommandWord argument) {
		return open.stream().anyMatch(rule -> rule.match(argument) == WordPattern.Match.MAYBE);
	}

	private RuleProgress follow(Predicate<CommandRule> fits) {
		if (reached) return this;

		Set<CommandRule> followed = open.stream()
				.filter(fits)
				.map(CommandRule::rest)
				.collect(Collectors.toUnmodifiableSet());

		return followed.stream().anyMatch(CommandRule::complete) ? new RuleProgress(true, Set.of()) : new RuleProgress(false, followed);
	}
}
