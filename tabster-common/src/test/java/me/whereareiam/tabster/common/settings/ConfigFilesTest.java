package me.whereareiam.tabster.common.settings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigFilesTest {
	@TempDir
	Path folder;

	@Test
	void aMissingFileIsWrittenWithItsDefaults() throws IOException {
		Settings settings = read();

		assertEquals(Locale.ENGLISH, settings.language().locale());
		assertEquals(Settings.Players.CLIENT, settings.language().players());
		assertTrue(Files.readString(folder.resolve("settings.yml")).contains("players: \"CLIENT\""));
	}

	// What Strata notes once the layout has changed for the first time.
	@Test
	void theVersionOfTheLayoutIsKept() throws IOException {
		Files.writeString(folder.resolve("settings.yml"), "_version: 0\nserver: survival-1\n");

		assertEquals("survival-1", read().server());
		assertTrue(Files.readString(folder.resolve("settings.yml")).contains("_version: 0"));
	}

	@Test
	void aFileThatCannotBeReadIsNamed() throws IOException {
		Files.writeString(folder.resolve("settings.yml"), "sever: survival-1\n");

		assertTrue(assertThrows(IllegalStateException.class, this::read).getMessage().contains("settings.yml"));
	}

	private Settings read() {
		return new ConfigFiles(ConfigFormat.open(folder), folder).read("settings", Settings.class);
	}
}
