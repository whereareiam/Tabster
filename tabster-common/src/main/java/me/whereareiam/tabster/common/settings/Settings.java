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
	/**
	 * The name of this server or proxy, which the condition {@code server} or {@code proxy} asks about; {@link ServerName}
	 * tells what else sets it.
	 */
	private @NotNull String server = "";
	private @NotNull Language language = new Language();
	private @NotNull Proxy proxy = new Proxy();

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
	 * What only a proxy asks about. It stands in every server's file as well, so that all of them can share one.
	 */
	@Getter
	@NoArgsConstructor
	public static class Proxy {
		private @NotNull Filter filter = Filter.ALL;
	}

	/**
	 * Whose commands a proxy filters.
	 */
	public enum Filter {
		/** Its own and those of the server a player is on. */
		ALL,
		/** Its own alone, and leaves each server's to the server. */
		PROXY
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
