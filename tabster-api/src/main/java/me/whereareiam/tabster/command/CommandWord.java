package me.whereareiam.tabster.command;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.Set;

/**
 * One word of a command: a word the command itself has, or a value the player gives it.
 *
 * <pre>{@code
 * reach.then(CommandWord.of("crew"))
 *      .then(CommandWord.of("invite"))
 *      .then(CommandWord.argument("<player>", "Alice"));
 * }</pre>
 */
@Getter
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class CommandWord {
	private static final char NAMESPACE_END = ':';

	/** The word, or an argument's name as the command gives it, {@code <player>}. */
	private final @NotNull String text;
	/** Whether the player gives the value. */
	private final boolean argument;
	/** What the player typed for an argument, or empty while it can still be anything. */
	private final @NotNull Optional<String> value;
	/** The command's own words that can stand in an argument's place, so none of them is its value. */
	private final @NotNull Set<String> beside;

	/**
	 * Returns a word of the command itself, or one of a command nothing more is known about than its text.
	 *
	 * @param text the word, without the slash of a command's first
	 * @return the word
	 */
	public static @NotNull CommandWord of(@NotNull String text) {
		return new CommandWord(text, false, Optional.empty(), Set.of());
	}

	/**
	 * Returns an argument the player gave.
	 *
	 * @param name  the argument's name, {@code <player>}
	 * @param value what the player typed
	 * @return the word
	 */
	public static @NotNull CommandWord argument(@NotNull String name, @NotNull String value) {
		return new CommandWord(name, true, Optional.of(value), Set.of());
	}

	/**
	 * Returns an argument nobody gave yet, such as one a client is told of before the player types.
	 *
	 * @param name   the argument's name, {@code <player>}
	 * @param beside the command's own words that can stand in its place
	 * @return the word
	 */
	public static @NotNull CommandWord anyValue(@NotNull String name, @NotNull Set<String> beside) {
		return new CommandWord(name, true, Optional.empty(), Set.copyOf(beside));
	}

	/**
	 * Returns the same word, or the same value, without the namespace in front of it: {@code kill} for
	 * {@code minecraft:kill}.
	 *
	 * @return the word, or empty when it has no namespace
	 */
	public @NotNull Optional<CommandWord> withoutNamespace() {
		if (!argument) return behindNamespace(text).map(CommandWord::of);

		return value.flatMap(CommandWord::behindNamespace).map(bare -> argument(text, bare));
	}

	private static Optional<String> behindNamespace(String word) {
		int end = word.indexOf(NAMESPACE_END);

		return end < 0 ? Optional.empty() : Optional.of(word.substring(end + 1));
	}
}
