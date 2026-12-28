package me.whereareiam.tabster.platform.bukkit.paper.player;

import com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent;
import com.destroystokyo.paper.event.brigadier.AsyncPlayerSendSuggestionsEvent;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.RootCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.adapter.brigadier.client.ClientTrees;
import me.whereareiam.tabster.adapter.brigadier.client.SentCommands;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.platform.bukkit.common.player.BukkitPlayers;
import me.whereareiam.tabster.platform.common.player.PlayerReach;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.Predicate;

/**
 * The commands of players' clients, as Paper's events tell of them.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class PaperClientCommands implements ClientCommands, Listener {
	private final @NotNull Plugin plugin;
	private final @NotNull BukkitPlayers players;
	private final @NotNull PlayerReach reach;

	private final ClientTrees<CommandSourceStack> trees = new ClientTrees<>();

	@Override
	public void open() {
		plugin.getServer().getPluginManager().registerEvents(this, plugin);
	}

	@Override
	public void close() {
		HandlerList.unregisterAll(this);
	}

	@Override
	public @NotNull SentCommands<CommandSourceStack> of(@NotNull UUID player) {
		return trees.of(player);
	}

	@Override
	public void send(@NotNull UUID player) {
		Player online = plugin.getServer().getPlayer(player);
		if (online != null) online.updateCommands();
	}

	@Override
	public boolean outdated(@NotNull UUID player, @NotNull CommandReach now) {
		return trees.outdated(player, now);
	}

	@Override
	public void forget(@NotNull UUID player) {
		trees.forget(player);
	}

	/**
	 * Leaves only the commands a player's groups show. Paper calls this twice for the same commands, the second time on the
	 * server's thread, where the player may be asked about.
	 *
	 * @param event the commands Paper is about to send
	 */
	@EventHandler(priority = EventPriority.HIGHEST)
	public void commands(@NotNull AsyncPlayerSendCommandsEvent<CommandSourceStack> event) {
		if (event.isAsynchronous()) return;

		UUID player = event.getPlayer().getUniqueId();
		RootCommandNode<CommandSourceStack> root = event.getCommandNode();
		trees.keep(player, root);
		root.getChildren().clear();

		CommandReach now = reach.now(players.of(event.getPlayer()));
		trees.tell(player, now).ifPresent(commands -> commands.list(root, now));
	}

	/**
	 * Leaves only the suggestions a player's groups show.
	 *
	 * @param event the suggestions Paper is about to send
	 */
	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void suggestions(@NotNull AsyncPlayerSendSuggestionsEvent event) {
		UUID player = event.getPlayer().getUniqueId();
		Predicate<Suggestion> shown = reach.known(player)
				.map(now -> of(player).shown(event.getBuffer(), now))
				.orElse(suggestion -> false);

		Suggestions sent = event.getSuggestions();
		event.setSuggestions(new Suggestions(sent.getRange(), sent.getList().stream().filter(shown).toList()));
	}
}
