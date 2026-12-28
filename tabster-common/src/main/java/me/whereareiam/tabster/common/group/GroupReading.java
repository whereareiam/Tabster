package me.whereareiam.tabster.common.group;

import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.common.condition.GroupConditions;
import me.whereareiam.tabster.common.group.config.GroupEntry;
import me.whereareiam.tabster.group.exception.GroupException;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Turns the groups of a file, and those inside them, into what is used.
 */
@RequiredArgsConstructor
final class GroupReading {
	private final @NotNull CommandSets sets;
	private final @NotNull GroupConditions conditions;
	private final @NotNull Declarations<GroupEntry> declared;

	/**
	 * Reads groups that lie beside each other.
	 *
	 * @param file    the file they are in
	 * @param entries the groups
	 * @throws GroupException when one cannot be used
	 */
	@NotNull List<Group> read(@NotNull String file, @NotNull List<GroupEntry> entries) {
		return entries.stream().map(entry -> read(file, entry)).toList();
	}

	private Group read(String file, GroupEntry entry) {
		declared.add(file, entry.id(), entry);
		String path = declared.place(entry.id());

		return new Group(sets.resolve(path, entry), read(file, entry.groups()), conditions.of(path + ": requires", entry.requires()));
	}
}
