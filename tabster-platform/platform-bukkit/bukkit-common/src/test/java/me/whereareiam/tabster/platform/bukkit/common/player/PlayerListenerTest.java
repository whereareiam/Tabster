package me.whereareiam.tabster.platform.bukkit.common.player;

import com.google.inject.AbstractModule;
import com.google.inject.Injector;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.platform.common.TabsterParts;
import me.whereareiam.tabster.platform.common.ToldClients;
import me.whereareiam.tabster.platform.common.player.OnlinePlayers;
import me.whereareiam.tabster.platform.common.player.PlayerReach;
import net.kyori.adventure.audience.Audience;
import org.bukkit.NamespacedKey;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlayerListenerTest {
	private static final String GROUPS = """
			groups:
			  - {id: everyone, commands: [help], requires: []}
			  - {id: nether, commands: [random], requires: [{world: "*:the_nether"}]}
			  - {id: survival, commands: [spawn], requires: [{server: survival-*}]}
			  - {id: staff, commands: [stop], requires: [{permission: tabster.group.staff}]}
			""";

	@TempDir
	Path folder;

	private final UUID id = UUID.randomUUID();
	private final Player player = mock(Player.class);
	private final World world = mock(World.class);
	private ToldClients clients;
	private PlayerListener listener;

	@BeforeEach
	void aPlayerJoinsInTheOverworld() throws IOException {
		when(player.getUniqueId()).thenReturn(id);
		when(player.getWorld()).thenReturn(world);
		when(world.getKey()).thenReturn(NamespacedKey.minecraft("overworld"));

		Injector parts = TabsterParts.of(folder, GROUPS, new Platform());
		clients = parts.getInstance(ToldClients.class);
		listener = parts.getInstance(PlayerListener.class);

		clients.tell(id, "help", "random", "spawn", "stop");
		listener.join(new PlayerJoinEvent(player, ""));
	}

	@Test
	void whoJoinsIsSentTheirCommands() {
		assertEquals(List.of(id), clients.sent());
	}

	@Test
	void aCommandNoGroupAllowsDoesNotRun() {
		assertFalse(sent("/help").isCancelled());
		assertTrue(sent("/stop").isCancelled());

		when(player.hasPermission("tabster.group.staff")).thenReturn(true);
		assertFalse(sent("/stop").isCancelled());
	}

	@Test
	void theServerAndTheWorldAreAskedAbout() {
		assertFalse(sent("/spawn").isCancelled());
		assertTrue(sent("/random").isCancelled());

		when(world.getKey()).thenReturn(NamespacedKey.minecraft("the_nether"));
		assertFalse(sent("/random").isCancelled());
	}

	private PlayerCommandPreprocessEvent sent(String command) {
		PlayerCommandPreprocessEvent event = new PlayerCommandPreprocessEvent(player, command, new HashSet<>());
		listener.command(event);

		return event;
	}

	private static final class Platform extends AbstractModule {
		@Override
		protected void configure() {
			bind(Server.class).toInstance(mock(Server.class));
			bind(Audiences.class).toInstance(new Nobody());
			bind(ClientCommands.class).to(ToldClients.class);
			bind(OnlinePlayers.class).to(BukkitPlayers.class);
		}

		@Provides
		@Singleton
		ToldClients clients(PlayerReach reach) {
			return new ToldClients(id -> reach.known(id).orElseThrow());
		}
	}

	private static final class Nobody implements Audiences {
		@Override
		public @NotNull Audience of(@NotNull CommandSender sender) {
			return Audience.empty();
		}

		@Override
		public void close() {
		}
	}
}
