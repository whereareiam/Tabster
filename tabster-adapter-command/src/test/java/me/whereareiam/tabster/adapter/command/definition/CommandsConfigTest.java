package me.whereareiam.tabster.adapter.command.definition;

import me.whereareiam.tabster.common.settings.ConfigFiles;
import me.whereareiam.tabster.common.settings.ConfigFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandsConfigTest {
	@TempDir
	Path folder;

	@Test
	void aNewInstallationIsGivenEveryCommand() throws IOException {
		assertEquals(List.of("tabster.command.reload", "tabster.command.hidden"), read().permissions());
		assertTrue(Files.readString(folder.resolve("commands.yml")).contains("{command} {alias} <player>"));
	}

	@Test
	void aChangeOfTheAdministratorStays() throws IOException {
		read();
		Path file = folder.resolve("commands.yml");
		Files.writeString(file, Files.readString(file).replace("tabster.command.reload", "server.reload"));

		assertEquals(List.of("server.reload", "tabster.command.hidden"), read().permissions());
	}

	private CommandsConfig read() {
		return new ConfigFiles(ConfigFormat.open(folder), folder).read("commands", CommandsConfig.class);
	}
}
