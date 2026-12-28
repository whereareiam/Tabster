package me.whereareiam.tabster.platform.velocity;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.adapter.command.CommandRegistration;
import me.whereareiam.tabster.integration.statistics.TabsterStatistics;
import me.whereareiam.tabster.platform.common.player.ClientFilter;
import me.whereareiam.tabster.platform.velocity.player.PlayerListener;
import me.whereareiam.tabster.platform.velocity.player.PlayerWorlds;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/**
 * Tabster while the proxy runs.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class ProxyTabster {
	private static final Duration SECOND = Duration.ofSeconds(1);

	private final @NotNull ProxyServer proxy;
	private final @NotNull PluginContainer plugin;
	private final @NotNull CommandRegistration commands;
	private final @NotNull PlayerListener players;
	private final @NotNull PlayerWorlds worlds;
	private final @NotNull ClientCommands clients;
	private final @NotNull ClientFilter filter;
	private final @NotNull TabsterStatistics statistics;

	void start() {
		commands.register();
		worlds.open();
		clients.open();
		proxy.getEventManager().register(plugin, players);
		proxy.getScheduler().buildTask(plugin, filter::update).delay(SECOND).repeat(SECOND).schedule();

		statistics.start();
	}

	void stop() {
		statistics.stop();
		clients.close();
		worlds.close();
	}
}
