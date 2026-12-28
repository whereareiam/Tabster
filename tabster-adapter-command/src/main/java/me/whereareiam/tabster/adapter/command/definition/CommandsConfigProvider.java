package me.whereareiam.tabster.adapter.command.definition;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.exception.ConfigException;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

/**
 * Reads {@code commands.yml} once, as Tabster starts, and writes what it lacks. A file that cannot be read stops the start.
 */
@Singleton
public final class CommandsConfigProvider implements Provider<CommandsConfig> {
	private static final String NAME = "commands";

	private final CommandsConfig config;

	@Inject
	CommandsConfigProvider(@NotNull Configura configura, @Named("configPath") @NotNull Path configPath) {
		Path file = configPath.resolve(NAME + configura.extension());
		try {
			config = configura.update(file, CommandsConfig.class);
		} catch (ConfigException exception) {
			throw new IllegalStateException("Tabster cannot read " + file + ": " + exception.getMessage(), exception);
		}
	}

	@Override
	public @NotNull CommandsConfig get() {
		return config;
	}
}
