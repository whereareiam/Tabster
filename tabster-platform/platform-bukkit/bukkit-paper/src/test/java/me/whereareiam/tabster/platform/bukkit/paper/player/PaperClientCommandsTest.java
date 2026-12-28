package me.whereareiam.tabster.platform.bukkit.paper.player;

import com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent;
import com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent;
import com.google.inject.AbstractModule;
import com.google.inject.Injector;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.platform.bukkit.common.player.Audiences;
import me.whereareiam.tabster.platform.bukkit.common.player.BukkitPlayers;
import me.whereareiam.tabster.platform.common.TabsterParts;
import me.whereareiam.tabster.platform.common.player.OnlinePlayers;
import me.whereareiam.tabster.platform.common.player.PlayerReach;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class PaperClientCommandsTest {
	private static final String GROUPS = "groups: [{id: everyone, commands: [help], requires: []}]";

	@TempDir
	Path folder;

	private final UUID id = UUID.randomUUID();
	private final Player player = mock(Player.class);
	private final RootCommandNode<CommandSourceStack> root = new RootCommandNode<>();
	private final MockedStatic<Bukkit> server = mockStatic(Bukkit.class);
	private PlayerReach reach;
	private PaperClientCommands clients;

	@BeforeEach
	void everyoneHasHelp() throws IOException {
		server.when(Bukkit::isPrimaryThread).thenReturn(true);
		when(player.getUniqueId()).thenReturn(id);
		Stream.of("help", "stop").forEach(name ->
				root.addChild(LiteralArgumentBuilder.<CommandSourceStack>literal(name).executes(run -> 1).build()));

		Injector parts = TabsterParts.of(folder, GROUPS, new Platform());
		reach = parts.getInstance(PlayerReach.class);
		clients = parts.getInstance(PaperClientCommands.class);
	}

	@AfterEach
	void theServerStops() {
		server.close();
	}

	@Test
	void onlyListedCommandsAreSent() {
		clients.commands(new AsyncPlayerSendCommandsEvent<>(player, root, true));

		assertEquals(List.of("help"), root.getChildren().stream().map(CommandNode::getName).toList());
		assertEquals(List.of("stop"), clients.of(id).hidden(reach.known(id).orElseThrow()));
		assertFalse(clients.outdated(id, reach.known(id).orElseThrow()));
	}

	@Test
	void theCallOnAnotherThreadChangesNothing() {
		server.when(Bukkit::isPrimaryThread).thenReturn(false);
		clients.commands(new AsyncPlayerSendCommandsEvent<>(player, root, false));

		assertEquals(2, root.getChildren().size());
	}

	@Test
	void onlyListedSuggestionsAreSent() {
		clients.commands(new AsyncPlayerSendCommandsEvent<>(player, root, true));

		assertEquals(List.of("help"), suggested().getList().stream().map(Suggestion::getText).toList());
	}

	@Test
	void nothingIsSuggestedBeforeThePlayersGroupsAreKnown() {
		assertTrue(suggested().isEmpty());
	}

	private Suggestions suggested() {
		StringRange name = StringRange.between(1, 1);
		Suggestions both = new Suggestions(name, List.of(new Suggestion(name, "help"), new Suggestion(name, "stop")));
		AsyncPlayerSendSuggestionsEvent event = new AsyncPlayerSendSuggestionsEvent(player, both, "/");
		clients.suggestions(event);

		return event.getSuggestions();
	}

	private static final class Platform extends AbstractModule {
		@Override
		protected void configure() {
			bind(Server.class).toInstance(mock(Server.class));
			bind(Plugin.class).toInstance(mock(Plugin.class));
			bind(Audiences.class).to(PaperAudiences.class);
			bind(ClientCommands.class).to(PaperClientCommands.class);
			bind(OnlinePlayers.class).to(BukkitPlayers.class);
		}
	}
}
