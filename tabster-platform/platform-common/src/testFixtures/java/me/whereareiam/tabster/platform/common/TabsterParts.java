package me.whereareiam.tabster.platform.common;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.TypeLiteral;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.semantica.Authority;
import me.whereareiam.statistica.common.StatisticaBuilder;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.settings.Installation;
import me.whereareiam.tabster.integration.statistics.StatisticsPlatform;
import me.whereareiam.tabster.platform.common.wiring.PluginConfiguration;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.UnaryOperator;

import static org.mockito.Mockito.mock;

/**
 * Tabster's own parts as a plugin makes them, reading a group file, on a platform a test provides.
 */
public final class TabsterParts extends AbstractModule {
	private TabsterParts() {
	}

	/**
	 * Makes the parts.
	 *
	 * @param folder   Tabster's folder
	 * @param groups   what its one group file says
	 * @param platform binds the platform's players and clients
	 * @return the parts
	 */
	public static @NotNull Injector of(@NotNull Path folder, @NotNull String groups, @NotNull Module platform) throws IOException {
		Path file = folder.resolve("groups").resolve("test.yml");
		Files.createDirectories(file.getParent());
		Files.writeString(file, groups);
		Files.writeString(folder.resolve("settings.yml"), "server: survival-1");

		PluginConfiguration plugin = new PluginConfiguration(folder, Installation.SERVER, new NoStatistics());

		return Guice.createInjector(plugin, new TabsterParts(), platform);
	}

	@Override
	protected void configure() {
		bind(Authority.class).toInstance(Authority.NONE);
		bind(new TypeLiteral<UnaryOperator<CommandReach>>() { }).toInstance(UnaryOperator.identity());
		bind(new TypeLiteral<Messenger<CommandSource, Component>>() { }).toInstance(messenger());
	}

	@SuppressWarnings("unchecked")
	private static Messenger<CommandSource, Component> messenger() {
		return mock(Messenger.class);
	}

	private static final class NoStatistics implements StatisticsPlatform {
		@Override
		public @NotNull String edition() {
			return "TEST";
		}

		@Override
		public @NotNull String version() {
			return "1.0.0";
		}

		@Override
		public @NotNull StatisticaBuilder<?> builder() {
			throw new UnsupportedOperationException("Tests send no statistics");
		}
	}
}
