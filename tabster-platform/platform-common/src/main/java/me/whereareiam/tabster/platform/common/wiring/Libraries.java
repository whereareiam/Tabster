package me.whereareiam.tabster.platform.common.wiring;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.attache.LibraryManager;
import me.whereareiam.attache.type.VerbosityMode;
import org.jetbrains.annotations.NotNull;

/**
 * The libraries a plugin's jar does not carry. They are downloaded on the first start and kept in the plugin's folder.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Libraries {
	/** Where they are kept below the plugin's folder. */
	public static final String FOLDER = ".libraries";
	private static final String REPOSITORY = "https://registry.whereareiam.me/maven/packages";

	/**
	 * Loads every library Tabster's modules declare.
	 *
	 * @param platform the platform's way to load one
	 */
	public static void load(@NotNull LibraryManager platform) {
		platform.setVerbosityMode(VerbosityMode.SUMMARY);
		platform.addMavenCentral();
		platform.addRepository(REPOSITORY);
		platform.loadDescriptors();
	}
}
