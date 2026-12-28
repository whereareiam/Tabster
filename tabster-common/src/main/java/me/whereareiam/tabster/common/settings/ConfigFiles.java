package me.whereareiam.tabster.common.settings;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.exception.ConfigException;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

/**
 * The files of Tabster's configuration that are read once, as it starts. What one lacks is written to it, and one that
 * cannot be read stops the start.
 */
@Singleton
public final class ConfigFiles {
	private final Configura configura;
	private final Path folder;

	/**
	 * Reads from a folder.
	 *
	 * @param configura reads and writes the files
	 * @param folder    Tabster's configuration
	 */
	@Inject
	public ConfigFiles(@NotNull Configura configura, @Named("configPath") @NotNull Path folder) {
		this.configura = configura;
		this.folder = folder;
	}

	/**
	 * Reads a file.
	 *
	 * @param name  its name without the extension
	 * @param model what it holds
	 * @param <T>   what it holds
	 * @return what it says
	 */
	public <T> @NotNull T read(@NotNull String name, @NotNull Class<T> model) {
		Path file = folder.resolve(name + configura.extension());
		try {
			return configura.update(file, model);
		} catch (ConfigException exception) {
			throw new IllegalStateException("Tabster cannot read " + file + ": " + ConfigProblem.describe(exception), exception);
		}
	}
}
