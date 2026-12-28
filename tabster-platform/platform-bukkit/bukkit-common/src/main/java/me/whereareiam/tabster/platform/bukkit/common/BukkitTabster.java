package me.whereareiam.tabster.platform.bukkit.common;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.adapter.command.CommandRegistration;
import me.whereareiam.tabster.integration.statistics.TabsterStatistics;
import me.whereareiam.tabster.platform.bukkit.common.player.Audiences;
import me.whereareiam.tabster.platform.bukkit.common.player.PlayerListener;
import me.whereareiam.tabster.platform.common.player.ClientFilter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

/**
 * Tabster while the server runs.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class BukkitTabster {
	private static final long SECOND = 20;

	private final @NotNull Plugin plugin;
	private final @NotNull CommandRegistration commands;
	private final @NotNull PlayerListener players;
	private final @NotNull Audiences audiences;
	private final @NotNull ClientCommands clients;
	private final @NotNull ClientFilter filter;
	private final @NotNull TabsterStatistics statistics;

	/**
	 * Registers {@code /tabster} and begins to filter, also for players who are online already, as after {@code /reload}.
	 */
	public void start() {
		commands.register();
		clients.open();
		plugin.getServer().getPluginManager().registerEvents(players, plugin);
		plugin.getServer().getScheduler().runTaskTimer(plugin, filter::update, SECOND, SECOND);
		plugin.getServer().getOnlinePlayers().forEach(Player::updateCommands);

		statistics.start();
	}

	/**
	 * Ends what the server does not end itself for a plugin that is disabled.
	 */
	public void stop() {
		statistics.stop();
		clients.close();
		audiences.close();
	}
}
