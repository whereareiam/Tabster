package me.whereareiam.tabster.common.group;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.exception.ConfigException;
import me.whereareiam.tabster.common.group.config.GroupsDocument;
import me.whereareiam.tabster.common.settings.ConfigProblem;
import me.whereareiam.tabster.group.exception.GroupException;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.SequencedMap;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * The files of {@code groups/}. They are the administrator's: Tabster writes one only when the folder is not there yet.
 */
@Singleton
public final class GroupFiles {
	private static final String FOLDER = "groups";
	private static final String FIRST = "default.yml";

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
	 * @return what each holds, by its name
	 * @throws GroupException when one cannot be read
	 */
	@NotNull SequencedMap<String, GroupsDocument> read() {
		try {
			if (Files.notExists(folder)) begin();

			SequencedMap<String, GroupsDocument> documents = new TreeMap<>();
			for (Path file : files()) documents.put(file.getFileName().toString(), document(file));

			return documents;
		} catch (IOException exception) {
			throw new GroupException("The folder " + folder + " cannot be read: " + exception.getMessage(), exception);
		}
	}

	private List<Path> files() throws IOException {
		try (Stream<Path> files = Files.list(folder)) {
			return files.filter(file -> file.toString().endsWith(configura.extension())).toList();
		}
	}

	// The first file allows everything, so nothing is hidden until an administrator says what is.
	private void begin() throws IOException {
		try (InputStream first = GroupFiles.class.getResourceAsStream(FIRST)) {
			if (first == null) throw new IOException("Tabster's jar lacks " + FIRST);

			Files.createDirectories(folder);
			Files.copy(first, folder.resolve(FIRST));
		}
	}

	private GroupsDocument document(Path file) {
		try {
			return configura.read(file, GroupsDocument.class);
		} catch (ConfigException exception) {
			throw new GroupException(file.getFileName() + ": " + ConfigProblem.describe(exception), exception);
		}
	}
}
