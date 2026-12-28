package me.whereareiam.tabster.common.settings;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.stream.Stream;

/**
 * What this server or proxy is called. The environment is asked before {@code settings.yml}, so that servers can share every file
 * and still have names of their own.
 */
@Getter
@Singleton
public final class ServerName {
	/** The environment variable that names the server. */
	public static final String VARIABLE = "TABSTER_SERVER";

	/** The name, or empty when nobody gave it one. */
	private final @NotNull Optional<String> name;

	@Inject
	ServerName(@NotNull Settings settings) {
		this(Optional.ofNullable(System.getenv(VARIABLE)).orElse(""), settings.server());
	}

	/**
	 * Names a server.
	 *
	 * @param environment the name the environment gives, or a blank text
	 * @param settings    the name in the settings, or a blank text
	 */
	public ServerName(@NotNull String environment, @NotNull String settings) {
		this.name = Stream.of(environment, settings).map(String::strip).filter(given -> !given.isEmpty()).findFirst();
	}
}
