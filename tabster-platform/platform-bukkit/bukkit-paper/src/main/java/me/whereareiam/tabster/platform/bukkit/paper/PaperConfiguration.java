package me.whereareiam.tabster.platform.bukkit.paper;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Provider;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.Stage;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.platform.paper.PaperKeystone;
import me.whereareiam.semantica.Authority;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.adapter.packetevents.PacketClientCommands;
import me.whereareiam.tabster.common.settings.Settings;
import me.whereareiam.tabster.common.text.TextsProvider;
import me.whereareiam.tabster.platform.bukkit.common.BukkitTabster;
import me.whereareiam.tabster.platform.bukkit.common.player.Audiences;
import me.whereareiam.tabster.platform.bukkit.common.wiring.BukkitConfiguration;
import me.whereareiam.tabster.platform.bukkit.paper.player.PaperAudiences;
import me.whereareiam.tabster.platform.bukkit.paper.player.PaperClientCommands;
import me.whereareiam.tabster.platform.bukkit.paper.player.StackSource;
import me.whereareiam.tabster.platform.common.player.PlayerReach;
import me.whereareiam.tabster.platform.common.wiring.Messengers;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.Plugin;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.paper.PaperCommandManager;
import org.jetbrains.annotations.NotNull;

/**
 * What only Paper has: its Adventure, its Brigadier and its events, which PacketEvents replaces where it is installed.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class PaperConfiguration extends AbstractModule {
	private static final String PACKETEVENTS = "packetevents";

	private final @NotNull Plugin plugin;

	/**
	 * Makes Tabster's parts.
	 *
	 * @param plugin the plugin
	 * @return Tabster, not started yet
	 */
	static @NotNull BukkitTabster tabster(@NotNull Plugin plugin) {
		return Guice.createInjector(Stage.PRODUCTION, new BukkitConfiguration(plugin, "PAPER"), new PaperConfiguration(plugin))
				.getInstance(BukkitTabster.class);
	}

	@Override
	protected void configure() {
		bind(Authority.class).toInstance(PaperKeystone.authority());
		bind(Audiences.class).to(PaperAudiences.class);
	}

	@Provides
	@Singleton
	ClientCommands clients(PlayerReach reach, Provider<PaperClientCommands> events) {
		if (plugin.getServer().getPluginManager().isPluginEnabled(PACKETEVENTS)) return new PacketClientCommands(reach::known);

		return events.get();
	}

	@Provides
	@Singleton
	CommandManager<CommandSource> manager() {
		return PaperCommandManager.<CommandSource>builder(SenderMapper.create(StackSource::new, PaperConfiguration::stack))
				.executionCoordinator(ExecutionCoordinator.simpleCoordinator())
				.buildOnEnable(plugin);
	}

	@Provides
	@Singleton
	Messenger<CommandSource, Component> messenger(TextsProvider texts, Settings settings) {
		return Messengers.of(PaperKeystone.messenger(plugin, source -> source), texts, settings);
	}

	private static CommandSourceStack stack(CommandSource source) {
		return ((StackSource) source).stack();
	}
}
