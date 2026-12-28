package me.whereareiam.tabster.group;

import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Whoever may have groups: a player, as the conditions of the groups ask about them.
 */
public interface GroupHolder {
	/**
	 * Tells whether they have a permission.
	 *
	 * @param permission the permission
	 * @return whether the platform gives it to them
	 */
	boolean hasPermission(@NotNull String permission);

	/**
	 * Names the world they are in.
	 *
	 * @return the world as the game names it, such as {@code minecraft:overworld}, or empty while nobody knows
	 */
	@NotNull Optional<String> world();

	/**
	 * Names the server they are on.
	 *
	 * @return the server, or empty while they are on none or it has no name
	 */
	@NotNull Optional<String> server();
}
