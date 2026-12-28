package me.whereareiam.tabster.platform.common.wiring;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.command.CommandConfiguration;
import me.whereareiam.tabster.command.PlayerCommands;
import me.whereareiam.tabster.common.CommonConfiguration;
import me.whereareiam.tabster.common.settings.Installation;
import me.whereareiam.tabster.group.GroupPermissions;
import me.whereareiam.tabster.integration.statistics.StatisticsPlatform;
import me.whereareiam.tabster.platform.common.player.ClientFilter;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.List;

/**
 * Tabster as a plugin: its common parts, and players' commands decided by what their clients are told. The plugin adds what
 * only its platform has.
 */
@RequiredArgsConstructor
public final class PluginConfiguration extends AbstractModule {
	private final @NotNull Path folder;
	private final @NotNull Installation installation;
	private final @NotNull StatisticsPlatform statistics;

	@Override
	protected void configure() {
		install(new CommonConfiguration());
		install(new CommandConfiguration());

		bind(Path.class).annotatedWith(Names.named("configPath")).toInstance(folder);
		bind(Installation.class).toInstance(installation);
		bind(StatisticsPlatform.class).toInstance(statistics);
		bind(PlayerCommands.class).to(ClientFilter.class);
		// These platforms know a permission as soon as somebody has it.
		bind(GroupPermissions.class).toInstance(List::of);
	}
}
