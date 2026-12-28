package me.whereareiam.tabster.adapter.command.definition;

import me.whereareiam.configura.Configura;
import me.whereareiam.configura.merge.MergeBehavior;
import me.whereareiam.configura.type.Format;
import me.whereareiam.configura.type.UnknownFieldPolicy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandsConfigProviderTest {
	private final Configura configura = Configura.builder()
			.format(Format.YAML)
			.mergeBehavior(MergeBehavior.builder().unknownFields(UnknownFieldPolicy.REJECT).build())
			.build();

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

	@Test
	void aFileThatCannotBeReadIsNamed() throws IOException {
		Files.writeString(folder.resolve("commands.yml"), "commands: [\n");

		assertTrue(assertThrows(IllegalStateException.class, this::read).getMessage().contains("commands.yml"));
	}

	private CommandsConfig read() {
		return new CommandsConfigProvider(configura, folder).get();
	}
}
