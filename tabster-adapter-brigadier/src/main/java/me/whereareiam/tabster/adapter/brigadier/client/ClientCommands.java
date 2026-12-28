package me.whereareiam.tabster.adapter.brigadier.client;

import me.whereareiam.tabster.command.CommandReach;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * How Tabster learns and changes what a server tells its players' clients, on a platform that does not let it read the
 * server's own commands.
 */
public interface ClientCommands {
	/**
	 * Begins to read and change what the server tells clients.
	 */
	void open();

	/**
	 * Leaves alone what the server tells clients from now on.
	 */
	void close();

	/**
	 * Returns what the server told a player's client.
	 *
	 * @param player the player
	 * @return the server's commands, none when it sent none yet
	 */
	@NotNull SentCommands<?> of(@NotNull UUID player);

	/**
	 * Sends a player's client their commands again.
	 *
	 * @param player the player, who is online
	 */
	void send(@NotNull UUID player);

	/**
	 * Tells whether a player's client knows other commands than they have by now.
	 *
	 * @param player the player
	 * @param reach  the reach of their groups now
	 * @return whether they need to be sent again
	 */
	boolean outdated(@NotNull UUID player, @NotNull CommandReach reach);

	/**
	 * Forgets a player who left.
	 *
	 * @param player the player
	 */
	void forget(@NotNull UUID player);
}
