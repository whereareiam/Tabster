package me.whereareiam.tabster.platform.neoforge.wiring;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Names;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.platform.neoforge.NeoForgeKeystone;
import me.whereareiam.keystone.platform.neoforge.NeoForgeText;
import me.whereareiam.semantica.Authority;
import me.whereareiam.tabster.adapter.command.CommandConfiguration;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.command.PlayerCommands;
import me.whereareiam.tabster.common.CommonConfiguration;
import me.whereareiam.tabster.common.settings.Settings;
import me.whereareiam.tabster.common.text.TextsProvider;
import me.whereareiam.tabster.group.GroupPermissions;
import me.whereareiam.tabster.integration.statistics.StatisticsPlatform;
import me.whereareiam.tabster.platform.neoforge.player.NeoForgePermissions;
import me.whereareiam.tabster.platform.neoforge.player.NeoForgePlayerCommands;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

/**
 * Tabster on NeoForge: its common parts and commands, with what only the game has. The network's translations, which the
 * server's Adventure knows, win over Tabster's own texts.
 */
@RequiredArgsConstructor
@Slf4j(topic = "Tabster")
public final class PlatformConfiguration extends AbstractModule {
	private final @NotNull Path folder;
	private final @NotNull StatisticsPlatform statistics;

	@Override
	protected void configure() {
		install(new CommonConfiguration());
		install(new CommandConfiguration());
		install(new ManagerConfiguration());

		bind(Path.class).annotatedWith(Names.named("configPath")).toInstance(folder);
		bind(Authority.class).toInstance(NeoForgeKeystone.authority());
		bind(GroupPermissions.class).to(NeoForgePermissions.class);
		bind(StatisticsPlatform.class).toInstance(statistics);
		bind(PlayerCommands.class).to(NeoForgePlayerCommands.class);
	}

	@Provides
	@Singleton
	Messenger<CommandSource, Component> messenger(TextsProvider texts, Settings settings) {
		Settings.Language language = settings.language();

		return NeoForgeKeystone.<CommandSource, Component>messenger(NeoForgeText.ADVENTURE, log, source -> source)
				.semantica(texts.semantica())
				.languages(languages -> languages
						.fallback(language.locale())
						.clientLanguage(language.players() == Settings.Players.CLIENT))
				.build();
	}
}
