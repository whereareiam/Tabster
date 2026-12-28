package me.whereareiam.tabster.platform.common.player;

import com.google.inject.AbstractModule;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.TypeLiteral;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.semantica.Message;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.platform.common.TabsterParts;
import me.whereareiam.tabster.platform.common.ToldClients;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class ClientFilterTest {
	private static final String GROUPS = """
			groups:
			  - {id: everyone, commands: [help], requires: []}
			  - {id: staff, commands: [stop], requires: [{permission: tabster.group.staff}]}
			""";

	@TempDir
	Path folder;

	private final Someone lena = new Someone();
	private Messenger<CommandSource, Component> messenger;
	private PlayerReach reach;
	private ToldClients clients;
	private ClientFilter filter;

	@BeforeEach
	void aPlayerJoins() throws IOException {
		Injector parts = TabsterParts.of(folder, GROUPS, new Platform(lena));
		messenger = parts.getInstance(Key.get(new TypeLiteral<Messenger<CommandSource, Component>>() { }));
		reach = parts.getInstance(PlayerReach.class);
		clients = parts.getInstance(ToldClients.class);
		filter = parts.getInstance(ClientFilter.class);

		clients.tell(lena.uniqueId(), "help", "stop");
		filter.welcome(lena);
	}

	@Test
	void aHiddenCommandAndAnUnknownOneAreAnswered() {
		assertFalse(filter.admits(lena, "/stop"));
		assertFalse(filter.admits(lena, "/nonsense"));

		verify(messenger, times(2)).send(eq(lena.source()), any(Message.class));
	}

	@Test
	void aListedCommandIsNotAnswered() {
		assertTrue(filter.admits(lena, "/help"));

		verifyNoInteractions(messenger);
	}

	@Test
	void aNewPermissionSendsTheCommandsAgainOnce() {
		filter.update();
		assertEquals(List.of(lena.uniqueId()), clients.sent());

		lena.staff = true;
		filter.update();
		filter.update();
		assertEquals(List.of(lena.uniqueId(), lena.uniqueId()), clients.sent());
		assertTrue(filter.allows(lena, "/stop"));
	}

	@Test
	void theNetworkKnowsAPlayersGroupsWhileTheyAreOnline() {
		assertTrue(reach.known(lena.uniqueId()).isPresent());

		filter.forget(lena.uniqueId());
		assertEquals(Optional.empty(), reach.known(lena.uniqueId()));
	}

	@Test
	void whatIsHiddenIsNamed() {
		assertEquals(Optional.of(List.of("stop")), filter.hiddenFrom("Lena"));
		assertEquals(Optional.empty(), filter.hiddenFrom("Nobody"));
	}

	private static final class Platform extends AbstractModule {
		private final Someone player;

		private Platform(Someone player) {
			this.player = player;
		}

		@Override
		protected void configure() {
			bind(ClientCommands.class).to(ToldClients.class);
			bind(OnlinePlayers.class).toInstance(new OnlyOne(player));
		}

		@Provides
		@Singleton
		ToldClients clients(PlayerReach reach) {
			return new ToldClients(id -> reach.known(id).orElseThrow());
		}
	}

	private record OnlyOne(Someone player) implements OnlinePlayers {
		@Override
		public @NotNull List<OnlinePlayer> all() {
			return List.of(player);
		}

		@Override
		public @NotNull Optional<OnlinePlayer> named(@NotNull String name) {
			return Optional.<OnlinePlayer>of(player).filter(online -> online.name().equals(name));
		}
	}

	private static final class Someone implements OnlinePlayer {
		private final UUID id = UUID.randomUUID();
		private final CommandSource source = new Source(id);
		private boolean staff;

		@Override
		public @NotNull UUID uniqueId() {
			return id;
		}

		@Override
		public @NotNull String name() {
			return "Lena";
		}

		@Override
		public @NotNull CommandSource source() {
			return source;
		}

		@Override
		public boolean hasPermission(@NotNull String permission) {
			return staff;
		}

		@Override
		public @NotNull Optional<String> world() {
			return Optional.empty();
		}

		@Override
		public @NotNull Optional<String> server() {
			return Optional.empty();
		}
	}

	private record Source(UUID id) implements CommandSource {
		@Override
		public @NotNull String name() {
			return "Lena";
		}

		@Override
		public @NotNull Optional<UUID> uniqueId() {
			return Optional.of(id);
		}

		@Override
		public @NotNull Optional<Locale> clientLanguage() {
			return Optional.empty();
		}

		@Override
		public @NotNull Audience audience() {
			return Audience.empty();
		}
	}
}
