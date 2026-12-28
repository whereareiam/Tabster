package me.whereareiam.tabster.command;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * The commands of the players who are online, as the platform sends and reads them.
 */
public interface PlayerCommands {
	/**
	 * Sends every player the commands they may use now, such as after the groups changed.
	 */
	void refresh();

	/**
	 * Lists what Tabster keeps from a player: the commands the server itself would let them use and none of their groups
	 * lists. A command with some of its subcommands listed is named by the others.
	 *
	 * @param player the player's name
	 * @return the commands without their slash, sorted, or empty when no such player is online
	 */
	@NotNull Optional<List<String>> hiddenFrom(@NotNull String player);

	/**
	 * Lists the players who are online.
	 *
	 * @return their names
	 */
	@NotNull List<String> online();
}
