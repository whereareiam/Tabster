package me.whereareiam.tabster.common.settings;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.merge.MergeBehavior;
import me.whereareiam.configura.type.Format;
import me.whereareiam.configura.type.UnknownFieldPolicy;
import me.whereareiam.strata.Strata;
import me.whereareiam.strata.adapter.configura.ConfigContext;
import me.whereareiam.strata.adapter.configura.ConfiguraTarget;
import me.whereareiam.strata.adapter.configura.StrataFeature;
import me.whereareiam.strata.migration.MigrationStream;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.List;
import java.util.OptionalInt;

/**
 * How Tabster's configuration is written, and how the files of an older Tabster are brought there.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ConfigFormat {
	// The name Strata keeps the version under; it never changes.
	private static final String STREAM = "tabster/config";
	private static final String VERSION_FILE = "settings";

	/**
	 * Brings a folder up to date and returns what reads its files, so nothing can be read in an older layout.
	 *
	 * @param folder Tabster's configuration
	 * @return what reads and writes the files
	 */
	public static @NotNull Configura open(@NotNull Path folder) {
		// A misspelled key would leave a rule out unnoticed, so a file with one is refused.
		Configura configura = Configura.builder()
				.format(Format.YAML)
				.feature(new StrataFeature())
				.mergeBehavior(MergeBehavior.builder().unknownFields(UnknownFieldPolicy.REJECT).build())
				.build();
		new Strata(List.of(migrations(configura, folder))).migrate();

		return configura;
	}

	// The layout has not changed yet. The first change is .migration(1, "<name>", ...) here, and none is ever renumbered:
	// a folder with settings but no version then starts at 0, and one without settings is new.
	private static MigrationStream<ConfigContext> migrations(Configura configura, Path folder) {
		String versionFile = VERSION_FILE + configura.extension();

		return MigrationStream.<ConfigContext>builder()
				.id(STREAM)
				.target(new ConfiguraTarget(configura, folder, versionFile))
				.baseline((files, latest) -> files.exists(versionFile) ? OptionalInt.of(0) : OptionalInt.empty())
				.build();
	}
}
