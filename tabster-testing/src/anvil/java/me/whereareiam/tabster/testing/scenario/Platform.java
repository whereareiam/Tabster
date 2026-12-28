package me.whereareiam.tabster.testing.scenario;

import me.whereareiam.anvil.api.process.type.Platforms;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

/**
 * A server or proxy Tabster runs on, and where it keeps what a journey installs or changes.
 */
public enum Platform {
	/** NeoForge, with Attache's locator beside Tabster. */
	NEOFORGE(Platforms.NEOFORGE, "mods", "config/tabster", "config/faststats"),
	/** Paper. */
	PAPER(Platforms.PAPER, "plugins", "plugins/Tabster", "plugins/faststats"),
	/** Spigot. */
	SPIGOT(Platforms.SPIGOT, "plugins", "plugins/Tabster", "plugins/faststats"),
	/** Velocity. */
	VELOCITY(Platforms.VELOCITY, "plugins", "plugins/tabster", "plugins/faststats");

	private final String anvil;
	private final Path installs;
	private final Path data;
	private final Path statistics;

	Platform(String anvil, String installs, String data, String statistics) {
		this.anvil = anvil;
		this.installs = Path.of(installs);
		this.data = Path.of(data);
		this.statistics = Path.of(statistics);
	}

	/** Returns what Anvil calls the platform. */
	@NotNull String anvil() {
		return anvil;
	}

	/** Returns the folder of the mods or plugins. */
	@NotNull Path installs() {
		return installs;
	}

	/** Returns Tabster's folder. */
	@NotNull Path data() {
		return data;
	}

	/** Returns FastStats' folder. */
	@NotNull Path statistics() {
		return statistics;
	}

	/** Returns where Tabster reads the groups. */
	public @NotNull Path groups() {
		return data.resolve("groups");
	}
}
