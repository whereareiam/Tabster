package me.whereareiam.tabster.testing.scenario;

import lombok.RequiredArgsConstructor;
import me.whereareiam.anvil.api.workspace.model.AssetSource;
import me.whereareiam.anvil.api.workspace.model.WorkspaceAsset;
import me.whereareiam.anvil.api.workspace.model.WorkspaceCache;
import me.whereareiam.anvil.api.workspace.model.WorkspacePlan;
import me.whereareiam.anvil.api.workspace.type.AssetInstallMode;
import me.whereareiam.anvil.api.workspace.type.CacheIdentity;
import me.whereareiam.tabster.testing.StatisticsReceiver;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Tabster installed on a server or proxy as an administrator does it, with its files and FastStats' settings.
 */
@RequiredArgsConstructor
final class Installation {
	private final Platform platform;
	private final WorkspacePlan.WorkspacePlanBuilder files = WorkspacePlan.builder();

	/** The arguments that send the statistics to the journey of a scenario instead of to FastStats. */
	static @NotNull List<String> statistics(@NotNull String scenario) {
		String address = StatisticsReceiver.of(scenario).address();

		return List.of("-Dfaststats.metrics-server=" + address, "-Dfaststats.error-tracker-server=" + address);
	}

	/** Installs Tabster and what loads its libraries. */
	@NotNull Installation tabster() {
		file("statistics", platform.statistics().resolve("config.properties"), StatisticsReceiver.CONFIG);
		plugin(platform.name().toLowerCase(Locale.ROOT));
		if (platform == Platform.NEOFORGE) return locator();

		files.asset(WorkspaceAsset.builder()
				.group("libraries")
				.source(AssetSource.artifact("libraries"))
				.target(platform.data().resolve(".libraries"))
				.mode(AssetInstallMode.SEED_ONCE)
				.build());

		return this;
	}

	/** Installs a mod or plugin the build provides. */
	@NotNull Installation plugin(@NotNull String artifact) {
		files.asset(WorkspaceAsset.builder()
				.group(artifact)
				.source(AssetSource.artifact(artifact))
				.target(platform.installs().resolve(artifact + ".jar"))
				.build());

		return this;
	}

	/** Writes a group file. */
	@NotNull Installation groups(@NotNull String name, @NotNull String text) {
		return file("groups", platform.groups().resolve(name + ".yml"), text);
	}

	/** Writes a file that is not Tabster's. */
	@NotNull Installation other(@NotNull WorkspaceAsset file) {
		files.asset(file);

		return this;
	}

	/** Writes {@code settings.yml}. */
	@NotNull Installation settings(@NotNull String text) {
		return file("settings", platform.data().resolve("settings.yml"), text);
	}

	@NotNull WorkspacePlan plan() {
		return files.build();
	}

	private Installation locator() {
		files.cache(WorkspaceCache.builder()
				.group("attache")
				.path(Path.of("attache", "libraries"))
				.identity(CacheIdentity.PROCESS)
				.build());

		return plugin("attache");
	}

	private Installation file(String group, Path target, String text) {
		files.asset(WorkspaceAsset.builder().group(group).source(AssetSource.text(text)).target(target).build());

		return this;
	}
}
