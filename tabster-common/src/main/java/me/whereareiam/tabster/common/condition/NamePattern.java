package me.whereareiam.tabster.common.condition;

import com.fasterxml.jackson.annotation.JsonCreator;
import me.whereareiam.tabster.common.reach.WordPattern;
import org.jetbrains.annotations.NotNull;

/**
 * The name of a server or world as a condition lists it, with {@code *} for any part of it.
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
}
