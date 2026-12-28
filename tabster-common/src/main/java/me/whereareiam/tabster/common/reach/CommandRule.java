package me.whereareiam.tabster.common.reach;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * The words of a listed command that are still to be typed.
 */
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class CommandRule {
	private static final String ANY = "*";

	private final List<String> words;

	/**
	 * Reads a command as a group lists it, with or without its slash.
	 */
	static @NotNull CommandRule of(@NotNull String command) {
		String written = command.strip();
		String words = written.startsWith("/") ? written.substring(1) : written;

		return new CommandRule(List.of(words.strip().split("\\s+")));
	}

	/**
	 * Returns what is left of the rule after a word, or empty when the word is another than the rule's next.
	 */
	@NotNull Optional<CommandRule> after(@NotNull String word) {
		String next = words.getFirst();
		if (!next.equals(ANY) && !next.equals(word)) return Optional.empty();

		return Optional.of(new CommandRule(words.subList(1, words.size())));
	}

	/**
	 * Tells whether every word was typed.
	 */
	boolean complete() {
		return words.isEmpty();
	}
}
