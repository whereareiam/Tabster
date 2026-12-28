package me.whereareiam.tabster.group;

import org.jetbrains.annotations.NotNull;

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
	 * @return the world as the platform names it, such as {@code minecraft:overworld}
	 */
	@NotNull String world();
}
