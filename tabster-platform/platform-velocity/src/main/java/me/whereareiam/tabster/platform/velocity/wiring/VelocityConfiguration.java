package me.whereareiam.tabster.platform.velocity.wiring;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.Stage;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.platform.velocity.VelocityKeystone;
import me.whereareiam.semantica.Authority;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.adapter.packetevents.PacketClientCommands;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.settings.Installation;
import me.whereareiam.tabster.common.settings.Settings;
import me.whereareiam.tabster.common.text.TextsProvider;
import me.whereareiam.tabster.platform.common.player.OnlinePlayers;
import me.whereareiam.tabster.platform.common.player.PlayerReach;
import me.whereareiam.tabster.platform.common.wiring.Messengers;
import me.whereareiam.tabster.platform.common.wiring.PluginConfiguration;
import me.whereareiam.tabster.platform.velocity.ProxyTabster;
import me.whereareiam.tabster.platform.velocity.player.ProxyPlayers;
import me.whereareiam.tabster.platform.velocity.player.ProxyReach;
import me.whereareiam.tabster.platform.velocity.player.ProxySource;
import net.kyori.adventure.text.Component;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.velocity.VelocityCommandManager;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.function.UnaryOperator;

/**
 * Tabster on Velocity: its common parts and commands, with what only the proxy has.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class VelocityConfiguration extends AbstractModule {
	private final @NotNull ProxyServer proxy;
	private final @NotNull PluginContainer plugin;
	private final @NotNull Logger logger;
	private final @NotNull Path folder;

	/**
	 * Makes Tabster's parts.
	 *
	 * @param proxy  the proxy
	 * @param plugin the plugin
	 * @param logger the plugin's logger
	 * @param folder the plugin's folder
	 * @return Tabster, not started yet
	 */
	public static @NotNull ProxyTabster tabster(
			@NotNull ProxyServer proxy,
			@NotNull PluginContainer plugin,
			@NotNull Logger logger,
			@NotNull Path folder
	) {
		return Guice.createInjector(Stage.PRODUCTION, new VelocityConfiguration(proxy, plugin, logger, folder))
				.getInstance(ProxyTabster.class);
	}

	@Override
	protected void configure() {
		install(new PluginConfiguration(folder, Installation.PROXY, new VelocityStatistics(proxy, plugin, logger, folder)));

		bind(ProxyServer.class).toInstance(proxy);
		bind(PluginContainer.class).toInstance(plugin);
		bind(Authority.class).toInstance(VelocityKeystone.authority());
		bind(OnlinePlayers.class).to(ProxyPlayers.class);
	}

	@Provides
	@Singleton
	UnaryOperator<CommandReach> scope(Settings settings) {
		if (settings.proxy().filter() == Settings.Filter.ALL) return UnaryOperator.identity();

		return groups -> new ProxyReach(groups, proxy.getCommandManager()::hasCommand);
	}

	@Provides
	@Singleton
	ClientCommands clients(ProxyPlayers players, PlayerReach reach) {
		return new PacketClientCommands(player -> players.identified(player).map(reach::now));
	}

	@Provides
	@Singleton
	CommandManager<CommandSource> manager() {
		return new VelocityCommandManager<>(plugin, proxy, ExecutionCoordinator.simpleCoordinator(),
				SenderMapper.create(ProxySource::new, VelocityConfiguration::sender));
	}

	@Provides
	@Singleton
	Messenger<CommandSource, Component> messenger(TextsProvider texts, Settings settings) {
		return Messengers.of(VelocityKeystone.messenger(proxy, plugin, logger, source -> source), texts, settings);
	}

	private static com.velocitypowered.api.command.CommandSource sender(CommandSource source) {
		return ((ProxySource) source).sender();
	}
}
