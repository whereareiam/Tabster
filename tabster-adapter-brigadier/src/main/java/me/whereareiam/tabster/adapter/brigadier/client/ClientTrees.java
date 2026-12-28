package me.whereareiam.tabster.adapter.brigadier.client;

import com.mojang.brigadier.tree.RootCommandNode;
import me.whereareiam.tabster.command.CommandReach;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What the server told each player's client, and the groups that counted when Tabster passed it on.
 *
 * @param <S> who runs the trees' commands
 */
public final class ClientTrees<S> {
	private final SentCommands<S> none = new SentCommands<>(new RootCommandNode<>());
	private final Map<UUID, Client<S>> clients = new ConcurrentHashMap<>();

	/**
	 * Keeps what the server tells a client, which was not passed on yet.
	 *
	 * @param player the player
	 * @param root   the server's tree
	 */
	public void keep(@NotNull UUID player, @NotNull RootCommandNode<S> root) {
		clients.put(player, new Client<>(new SentCommands<>(root), Optional.empty()));
	}

	/**
	 * Notes that a client is told what a player's groups show.
	 *
	 * @param player the player
	 * @param reach  the reach of their groups before a command's first word
	 * @return the server's commands, or empty when it sent none yet
	 */
	public @NotNull Optional<SentCommands<S>> tell(@NotNull UUID player, @NotNull CommandReach reach) {
		return Optional.ofNullable(clients.computeIfPresent(player, (id, client) -> new Client<>(client.commands(), Optional.of(reach))))
				.map(Client::commands);
	}

	/**
	 * Returns what the server told a client.
	 *
	 * @param player the player
	 * @return the server's commands, none when it sent none yet
	 */
	public @NotNull SentCommands<S> of(@NotNull UUID player) {
		Client<S> client = clients.get(player);

		return client == null ? none : client.commands();
	}

	/**
	 * Tells whether a client knows other commands than the player has by now.
	 *
	 * @param player the player
	 * @param reach  the reach of their groups now
	 * @return whether the server told it something and other groups counted then
	 */
	public boolean outdated(@NotNull UUID player, @NotNull CommandReach reach) {
		Client<S> client = clients.get(player);

		return client != null && !client.told().equals(Optional.of(reach));
	}

	/**
	 * Forgets a player who left.
	 *
	 * @param player the player
	 */
	public void forget(@NotNull UUID player) {
		clients.remove(player);
	}

	private record Client<S>(SentCommands<S> commands, Optional<CommandReach> told) {
	}
}
