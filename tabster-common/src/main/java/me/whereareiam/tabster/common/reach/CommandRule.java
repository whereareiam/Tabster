package me.whereareiam.tabster.common.reach;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/**
 * A command as a group lists it, or the words of it that are still to be typed.
 */
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class CommandRule {
	@Getter
	private final @NotNull List<WordPattern> words;

	/**
	 * Reads a command, with or without its slash.
	 *
	 * @param command the command, each of its words a {@link WordPattern}
	 * @return the rule
	 * @throws IllegalArgumentException when it has no word or one cannot be read
	 */
	public static @NotNull CommandRule of(@NotNull String command) {
		return of(command, WordPattern::of);
	}

	/**
	 * Reads a command each word of which is a regular expression.
	 *
	 * @param command the expressions, with a space between them
	 * @return the rule
	 * @throws IllegalArgumentException when it has no word or one is no regular expression
	 */
	public static @NotNull CommandRule expression(@NotNull String command) {
		return of(command, WordPattern::expression);
	}

	/**
	 * Builds a rule from already-parsed word patterns.
	 *
	 * @param words the words of the rule, nonempty
	 * @return the rule
	 * @throws IllegalArgumentException when no word is given
	 */
	public static @NotNull CommandRule ofWords(@NotNull List<WordPattern> words) {
		if (words.isEmpty()) throw new IllegalArgumentException("a command has no word");

		return new CommandRule(List.copyOf(words));
	}

	/**
	 * Tells how the next word fits.
	 */
	@NotNull WordPattern.Match match(@NotNull CommandWord word) {
		return words.getFirst().match(word);
	}

	/**
	 * Returns what is left of the rule after its next word.
	 */
	@NotNull CommandRule rest() {
		return new CommandRule(words.subList(1, words.size()));
	}

	/**
	 * Tells whether every word was typed.
	 */
	boolean complete() {
		return words.isEmpty();
	}

	private static CommandRule of(String command, Function<String, WordPattern> pattern) {
		String written = command.strip();
		String words = written.startsWith("/") ? written.substring(1).strip() : written;
		if (words.isEmpty()) throw new IllegalArgumentException("a command has no word");

		return new CommandRule(Arrays.stream(words.split("\\s+")).map(pattern).toList());
	}
}
