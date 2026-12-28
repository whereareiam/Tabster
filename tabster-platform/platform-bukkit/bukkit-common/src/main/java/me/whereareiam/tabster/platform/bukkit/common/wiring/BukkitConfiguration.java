package me.whereareiam.tabster.platform.bukkit.common.wiring;

import com.google.inject.AbstractModule;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.settings.Installation;
import me.whereareiam.tabster.platform.bukkit.common.player.BukkitPlayers;
import me.whereareiam.tabster.platform.common.player.OnlinePlayers;
import me.whereareiam.tabster.platform.common.wiring.PluginConfiguration;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.function.UnaryOperator;

/**
 * Tabster on a server of Bukkit's family. Paper and Spigot add their own Adventure and Cloud.
 */
@RequiredArgsConstructor
public final class BukkitConfiguration extends AbstractModule {
	private final @NotNull Plugin plugin;
	private final @NotNull String edition;

	@Override
	protected void configure() {
		install(new PluginConfiguration(plugin.getDataFolder().toPath(), Installation.SERVER, new BukkitStatistics(plugin, edition)));

		bind(Plugin.class).toInstance(plugin);
		bind(Server.class).toInstance(plugin.getServer());
		bind(OnlinePlayers.class).to(BukkitPlayers.class);
		// A server knows no commands but its own.
		bind(new TypeLiteral<UnaryOperator<CommandReach>>() { }).toInstance(UnaryOperator.identity());
	}
}
