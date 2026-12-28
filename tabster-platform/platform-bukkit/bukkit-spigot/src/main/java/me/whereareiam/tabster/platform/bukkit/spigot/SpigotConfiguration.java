package me.whereareiam.tabster.platform.bukkit.spigot;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.Stage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.platform.bukkit.BukkitKeystone;
import me.whereareiam.semantica.Authority;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.adapter.packetevents.PacketClientCommands;
import me.whereareiam.tabster.common.settings.Settings;
import me.whereareiam.tabster.common.text.TextsProvider;
import me.whereareiam.tabster.platform.bukkit.common.BukkitTabster;
import me.whereareiam.tabster.platform.bukkit.common.player.Audiences;
import me.whereareiam.tabster.platform.bukkit.common.player.BukkitPlayers;
import me.whereareiam.tabster.platform.bukkit.common.player.BukkitSource;
import me.whereareiam.tabster.platform.bukkit.common.wiring.BukkitConfiguration;
import me.whereareiam.tabster.platform.common.player.PlayerReach;
import me.whereareiam.tabster.platform.common.wiring.Messengers;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.LegacyPaperCommandManager;
import org.jetbrains.annotations.NotNull;

/**
 * What only Spigot needs: an Adventure of Tabster's own, and PacketEvents for what the server tells clients.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class SpigotConfiguration extends AbstractModule {
	private final @NotNull Plugin plugin;

	/**
	 * Makes Tabster's parts.
	 *
	 * @param plugin the plugin
	 * @return Tabster, not started yet
	 */
	static @NotNull BukkitTabster tabster(@NotNull Plugin plugin) {
		return Guice.createInjector(Stage.PRODUCTION, new BukkitConfiguration(plugin, "SPIGOT"), new SpigotConfiguration(plugin))
				.getInstance(BukkitTabster.class);
	}

	@Override
	protected void configure() {
		bind(Authority.class).toInstance(BukkitKeystone.authority());
		bind(Audiences.class).to(SpigotAudiences.class);
	}

	@Provides
	@Singleton
	ClientCommands clients(PlayerReach reach) {
		return new PacketClientCommands(reach::known);
	}

	@Provides
	@Singleton
	CommandManager<CommandSource> manager(BukkitPlayers players) {
		return new LegacyPaperCommandManager<>(plugin, ExecutionCoordinator.simpleCoordinator(),
				SenderMapper.create(players::source, SpigotConfiguration::sender));
	}

	@Provides
	@Singleton
	Messenger<CommandSource, Component> messenger(SpigotAudiences audiences, TextsProvider texts, Settings settings) {
		return Messengers.of(BukkitKeystone.messenger(plugin, audiences.audiences(), source -> source), texts, settings);
	}

	private static CommandSender sender(CommandSource source) {
		return ((BukkitSource) source).sender();
	}
}
