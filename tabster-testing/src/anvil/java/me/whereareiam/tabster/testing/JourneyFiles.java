package me.whereareiam.tabster.testing;

import lombok.RequiredArgsConstructor;
import me.whereareiam.anvil.api.exception.ProcessException;
import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.tabster.testing.scenario.Platform;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tabster's group files on a server or proxy of a journey, changed as an administrator changes them.
 */
@RequiredArgsConstructor
final class JourneyFiles {
	private static final Duration STOP = Duration.ofSeconds(30);

	private final ScenarioContext anvil;
	private final String process;
	private final Platform platform;

	void write(@NotNull String file, @NotNull String text) throws IOException {
		Path folder = Path.of(anvil.processes().get(process).files().location());
		Files.writeString(folder.resolve(platform.groups()).resolve(file + ".yml"), text);
	}

	/** Restarts with a file Tabster cannot use, which has to end the start instead of showing every command. */
	void aBadFileStopsTheStart() throws IOException {
		write("broken", "groups: [{id: broken, comands: [msg], requires: []}]");
		try {
			// A server may say that it is ready while it is about to stop.
			anvil.processes().restart(process).console().watchFromStart().printed(JourneyFiles::stops, STOP);
		} catch (ProcessException stopped) {
			// It ended before Anvil could take it for ready.
		}

		String log = anvil.processes().get(process).files().read("logs/latest.log");
		assertTrue(log.contains("comands"), "The log does not name what is wrong with the file");
	}

	private static boolean stops(String line) {
		return line.contains("Stopping server") || line.contains("Shutting down the proxy");
	}
}
