package me.whereareiam.tabster.group;

import me.whereareiam.tabster.group.model.CommandGroup;
import org.jetbrains.annotations.NotNull;

/**
 * Whoever may have groups: a player, whom the platform asks for the group's permission.
 */
@FunctionalInterface
public interface GroupHolder {
	/**
	 * Tells whether they were given a group. A group that is everyone's is not asked about.
	 *
	 * @param group the group
	 * @return whether they have it
	 */
	boolean holds(@NotNull CommandGroup group);
}
