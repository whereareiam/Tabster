package me.whereareiam.tabster.common.text;

import me.whereareiam.semantica.Authority;
import me.whereareiam.semantica.catalog.Catalog;
import me.whereareiam.tabster.common.settings.ConfigFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextsProviderTest {
	@TempDir
	Path folder;

	@Test
	void anAdministratorWordsATextInOneFilePerLanguage() throws IOException {
		texts();
		Path english = folder.resolve("languages/en.yml");
		assertTrue(Files.readString(english).startsWith("topic:"), Files.readString(english));

		Files.writeString(english, "command:\n  unknown: \"What is /{command}?\"\n");
		Files.writeString(folder.resolve("languages/de.yml"), "command:\n  unknown: \"Was ist /{command}?\"\n");

		Catalog catalog = texts();
		assertEquals("What is /{command}?", text(catalog, Locale.ENGLISH));
		assertEquals("Was ist /{command}?", text(catalog, Locale.GERMAN));
	}

	private Catalog texts() {
		return new TextsProvider(ConfigFormat.open(folder), folder, Set.of(), Authority.NONE).semantica().getCatalog();
	}

	private static String text(Catalog catalog, Locale language) {
		return catalog.entry(language, "tabster.command.unknown").orElseThrow().source();
	}
}
