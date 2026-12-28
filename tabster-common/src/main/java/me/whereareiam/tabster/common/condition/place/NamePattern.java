package me.whereareiam.tabster.common.condition.place;

import com.fasterxml.jackson.annotation.JsonCreator;
import me.whereareiam.tabster.common.reach.WordPattern;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * The name of a server, proxy or world as a condition lists it, with {@code *} for any part of it.
 */
final class NamePattern {
	private final WordPattern pattern;

	/**
	 * Reads a name.
	 *
	 * @param written the name
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	NamePattern(@NotNull String written) {
		this.pattern = WordPattern.of(written);
	}

	/**
	 * Tells whether a name is meant.
	 */
	boolean fits(@NotNull String name) {
		return pattern.fits(name);
	}

	/**
	 * Tells whether one of several patterns means a name.
	 *
	 * @param patterns the patterns
	 * @param name     the name; empty when there is none, which no pattern means
	 */
	static boolean anyFits(@NotNull List<NamePattern> patterns, @NotNull Optional<String> name) {
		return name.filter(known -> patterns.stream().anyMatch(pattern -> pattern.fits(known))).isPresent();
	}
}
