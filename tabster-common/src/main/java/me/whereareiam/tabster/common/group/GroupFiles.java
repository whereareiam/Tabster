package me.whereareiam.tabster.common.group;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.exception.ConfigException;
import me.whereareiam.tabster.common.group.config.GroupDocument;
import me.whereareiam.tabster.group.exception.GroupException;
import me.whereareiam.tabster.group.model.CommandGroup;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The group files, {@code groups/<id>.yml}, a group each. They are the administrator's: Tabster writes one only when the
 * folder is not there yet.
 */
@Singleton
public final class GroupFiles {
	private static final String FOLDER = "groups";
	private static final String FIRST = "everyone";
	// What a permission's name may hold on every platform.
	private static final Pattern ID = Pattern.compile("[a-z0-9_-]+");

	private final Configura configura;
	private final Path folder;

	@Inject
	GroupFiles(@NotNull Configura configura, @Named("configPath") @NotNull Path configPath) {
		this.configura = configura;
		this.folder = configPath.resolve(FOLDER);
	}

	/**
	 * Reads every file of the folder.
	 *
	 * @throws GroupException when one cannot be read
	 */
	@NotNull List<CommandGroup> read() {
		try {
			if (Files.notExists(folder)) begin();

			try (Stream<Path> files = Files.list(folder)) {
				return files.filter(file -> file.toString().endsWith(configura.extension())).sorted().map(this::group).toList();
			}
		} catch (IOException exception) {
			throw new GroupException("The folder " + folder + " cannot be read: " + exception.getMessage(), exception);
		}
	}

	private void begin() throws IOException {
		Files.createDirectories(folder);
		configura.write(folder.resolve(FIRST + configura.extension()), GroupDocument.everything());
	}

	private CommandGroup group(Path file) {
		String name = file.getFileName().toString();
		String id = name.substring(0, name.length() - configura.extension().length());
		if (!ID.matcher(id).matches()) throw new GroupException(name + ": a group's name has only small letters, digits, - and _");

		try {
			return configura.read(file, GroupDocument.class).toGroup(id);
		} catch (ConfigException exception) {
			throw new GroupException(name + ": " + exception.getMessage(), exception);
		}
	}
}
