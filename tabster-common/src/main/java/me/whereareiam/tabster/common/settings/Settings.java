package me.whereareiam.tabster.common.settings;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

/**
 * {@code settings.yml}. A change takes effect on the next start.
 */
@Getter
@NoArgsConstructor
public class Settings {
	/** This server's name, which the condition {@code server} asks about; {@link ServerName} tells what else sets it. */
	private @NotNull String server = "";
	private @NotNull Language language = new Language();

	/**
	 * The languages Tabster's texts are shown in.
	 */
	@Getter
	@NoArgsConstructor
	public static class Language {
		/** The language of the console, and of whoever's own is missing. */
		private @NotNull String fallback = "en";
		private @NotNull Players players = Players.CLIENT;

		/**
		 * Returns the language of {@link #fallback}.
		 *
		 * @return the language
		 */
		public @NotNull Locale locale() {
			return Locale.forLanguageTag(fallback);
		}
	}

	/**
	 * Which language a player gets.
	 */
	public enum Players {
		/** The language of their client, then the fallback. */
		CLIENT,
		/** The fallback, for every player. */
		FALLBACK
	}
}
