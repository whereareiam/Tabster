package me.whereareiam.tabster.common.reach;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

/**
 * One word as an administrator writes it: the word itself, {@code *} for any part of it, {@code |} between words any of
 * which fits, or a regular expression. The case of letters does not matter.
 */
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class WordPattern {
	private static final String ANY = "*";
	private static final String ARGUMENT = "<";
	private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;

	@Getter
	private final @NotNull String written;
	@Getter
	private final boolean expression;
	@EqualsAndHashCode.Exclude
	private final List<Alternative> alternatives;

	/**
	 * Reads a word with {@code *} and {@code |}.
	 *
	 * @param written the word
	 * @return the pattern
	 * @throws IllegalArgumentException when a {@code |} has no word on one side
	 */
	public static @NotNull WordPattern of(@NotNull String written) {
		return new WordPattern(written, false, Arrays.stream(written.split("\\|", -1)).map(word -> alternative(written, word)).toList());
	}

	/**
	 * Reads a regular expression, which has to fit the whole word.
	 *
	 * @param written the expression
	 * @return the pattern
	 * @throws IllegalArgumentException when it is none
	 */
	public static @NotNull WordPattern expression(@NotNull String written) {
		try {
			return new WordPattern(written, true, List.of(alternative(written, Pattern.compile(written, FLAGS))));
		} catch (PatternSyntaxException exception) {
			throw new IllegalArgumentException("\"" + written + "\" is no regular expression: " + exception.getDescription(), exception);
		}
	}

	/**
	 * Tells whether a word fits.
	 *
	 * @param word the word
	 * @return whether one of the alternatives is that word
	 */
	public boolean fits(@NotNull String word) {
		return alternatives.stream().anyMatch(alternative -> alternative.fits().test(word));
	}

	/**
	 * Tells whether a word of a command fits: an argument by its name, {@code <player>}, or by its value.
	 */
	@NotNull Match match(@NotNull CommandWord word) {
		if (!word.argument()) return fits(word.text()) ? Match.YES : Match.NO;

		return alternatives.stream().map(alternative -> argument(alternative, word)).max(Match::compareTo).orElse(Match.NO);
	}

	private Match argument(Alternative alternative, CommandWord word) {
		if (alternative.any()) return Match.YES;
		if (alternative.namesArgument()) return alternative.fits().test(word.text()) ? Match.YES : Match.NO;
		if (word.value().isPresent()) return alternative.fits().test(word.value().get()) ? Match.YES : Match.NO;

		return word.beside().stream().anyMatch(alternative.fits()) ? Match.NO : Match.MAYBE;
	}

	private static Alternative alternative(String written, String word) {
		if (word.isEmpty()) throw new IllegalArgumentException("a | stands without a word in \"" + written + "\"");
		if (!word.contains(ANY)) return new Alternative(false, word.startsWith(ARGUMENT), word::equalsIgnoreCase);

		String expression = Arrays.stream(word.split("\\*", -1)).map(Pattern::quote).collect(Collectors.joining(".*"));

		return alternative(word, Pattern.compile(expression, FLAGS | Pattern.DOTALL));
	}

	private static Alternative alternative(String word, Pattern pattern) {
		return new Alternative(word.equals(ANY), word.startsWith(ARGUMENT), pattern.asMatchPredicate());
	}

	/**
	 * Whether a word fits, as far as it is known.
	 */
	enum Match {
		/** It does not. */
		NO,
		/** It depends on the value the player gives. */
		MAYBE,
		/** It does. */
		YES
	}

	private record Alternative(boolean any, boolean namesArgument, Predicate<String> fits) {
	}
}
