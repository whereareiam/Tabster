package me.whereareiam.tabster.platform.common.player;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * The players on the platform.
 */
public interface OnlinePlayers {
	/**
	 * Lists everyone who is online.
	 *
	 * @return the players
	 */
	@NotNull List<OnlinePlayer> all();

	/**
	 * Finds a player.
	 *
	 * @param name the player's name
	 * @return the player, or empty when they are not online
	 */
	@NotNull Optional<OnlinePlayer> named(@NotNull String name);
}
