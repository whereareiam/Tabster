package me.whereareiam.tabster.platform.common.player;

import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.group.GroupHolder;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * A player on the platform: whoever has groups, and whoever is answered.
 */
public interface OnlinePlayer extends GroupHolder {
	/**
	 * Returns the player's id.
	 *
	 * @return the id
	 */
	@NotNull UUID uniqueId();

	/**
	 * Returns the player's name.
	 *
	 * @return the name
	 */
	@NotNull String name();

	/**
	 * Returns the player as whoever runs a command.
	 *
	 * @return the source
	 */
	@NotNull CommandSource source();
}
