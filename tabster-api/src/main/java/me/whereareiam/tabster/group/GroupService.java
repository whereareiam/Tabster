package me.whereareiam.tabster.group;

import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.group.exception.GroupException;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The groups of commands, from their files.
 */
public interface GroupService {
	/**
	 * Lists the groups, those inside others among them.
	 *
	 * @return every group's id, sorted
	 */
	@NotNull List<String> groups();

	/**
	 * Lists the permissions the groups' conditions ask about, for a platform that has to know a permission before anybody
	 * can have it.
	 *
	 * @return the permissions, sorted
	 */
	@NotNull List<String> permissions();

	/**
	 * Begins to read a command of someone, before its first word. Two answers are equal when the same groups count.
	 *
	 * @param holder who may have groups
	 * @return the reach into every group whose conditions they meet now
	 */
	@NotNull CommandReach reach(@NotNull GroupHolder holder);

	/**
	 * Reads the files again.
	 *
	 * @throws GroupException when a file cannot be used; the groups then stay as they were
	 */
	void reload();
}
