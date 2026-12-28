package me.whereareiam.tabster.platform.common.wiring;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.platform.MessengerBuilder;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.common.settings.Settings;
import me.whereareiam.tabster.common.text.TextsProvider;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * Makes what Tabster sends its texts through. The network's translations, which the platform's Adventure knows, win over
 * Tabster's own texts.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Messengers {
	/**
	 * Makes a messenger.
	 *
	 * @param platform the platform's own, begun and not configured yet
	 * @param texts    Tabster's texts
	 * @param settings which languages they are shown in
	 * @return the messenger
	 */
	public static @NotNull Messenger<CommandSource, Component> of(
			@NotNull MessengerBuilder<CommandSource, Component, ?> platform,
			@NotNull TextsProvider texts,
			@NotNull Settings settings
	) {
		Settings.Language language = settings.language();

		return platform
				.semantica(texts.semantica())
				.languages(languages -> languages
						.fallback(language.locale())
						.clientLanguage(language.players() == Settings.Players.CLIENT))
				.build();
	}
}
