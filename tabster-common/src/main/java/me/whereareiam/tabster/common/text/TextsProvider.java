package me.whereareiam.tabster.common.text;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import me.whereareiam.configura.Configura;
import me.whereareiam.semantica.Authority;
import me.whereareiam.semantica.catalog.Layer;
import me.whereareiam.semantica.common.Semantica;
import me.whereareiam.semantica.issue.Issue;
import me.whereareiam.semantica.source.file.ClasspathSource;
import me.whereareiam.semantica.source.file.FileSource;
import me.whereareiam.semantica.syntax.icu.IcuSyntax;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

/**
 * Every text Tabster shows, in each reader's language:
 *
 * <pre>
 * defaults    the declared texts, in English: Tabster's own ({@link TabsterMessages}) and those of the libraries it sends
 *             through, such as Commandant's (each a {@link Layer} bound in a set)
 * overrides   languages/&lt;locale&gt;.yml, an administrator's own wording of Tabster's texts, whose keys leave out
 *             "tabster."; Tabster writes the English one when it is missing, so every text to change is there
 * authority   the network's translations, asked first for every text they have
 * </pre>
 */
@Getter
@Singleton
@Slf4j(topic = "Tabster")
public final class TextsProvider {
	private static final String OWN = "tabster";

	/** Resolves every text, for the messenger that sends them. */
	private final @NotNull Semantica semantica;
	/** Tabster's own texts. */
	private final @NotNull TabsterMessages messages = new GeneratedTabsterMessages();

	@Inject
	TextsProvider(
			@NotNull Configura configura,
			@Named("configPath") @NotNull Path configPath,
			@NotNull Set<Layer> libraries,
			@NotNull Authority authority
	) {
		Path languages = configPath.resolve("languages");
		ClasspathSource own = ClasspathSource.of(TabsterMessages.class, configura);
		write(own, languages);

		Semantica.Builder builder = Semantica.builder().syntax(new IcuSyntax()).defaultLocale(Locale.ENGLISH).issues(TextsProvider::note);
		libraries.forEach(builder::layer);
		this.semantica = builder
				.layer(Layer.of(own, Layer.DEFAULTS))
				.layer(Layer.of(FileSource.builder(languages, configura).prefix(OWN).build(), Layer.OVERRIDES))
				.authority(authority)
				.build();
	}

	// Leaves every file an administrator has as it is. Without the folder, the texts still show from the jar.
	private static void write(ClasspathSource own, Path languages) {
		try {
			own.writeMissing(languages, OWN);
		} catch (IOException exception) {
			log.warn("Tabster's texts cannot be written to {}", languages, exception);
		}
	}

	private static void note(Issue issue) {
		log.warn("Tabster's texts: {}", issue);
	}
}
