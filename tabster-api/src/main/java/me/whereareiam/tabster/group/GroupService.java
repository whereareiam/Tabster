package me.whereareiam.tabster.group;

import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.group.exception.GroupException;
import me.whereareiam.tabster.group.model.CommandGroup;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The groups of commands, from their files.
 */
public interface GroupService {
	/**
	 * Lists the groups.
	 *
	 * @return every group, by id
	 */
	@NotNull List<CommandGroup> groups();

	/**
	 * Begins to read a command of someone, before its first word.
	 *
	 * @param holder who may have groups
	 * @return the reach into everything their groups list, those that are everyone's among them
	 */
	@NotNull CommandReach reach(@NotNull GroupHolder holder);

	/**
	 * Reads the files again.
	 *
	 * @throws GroupException when a file cannot be used; the groups then stay as they were
	 */
	void reload();
}
