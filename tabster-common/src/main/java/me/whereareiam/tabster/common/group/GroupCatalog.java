package me.whereareiam.tabster.common.group;

import lombok.Getter;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.condition.GroupConditions;
import me.whereareiam.tabster.common.group.config.CommandLists;
import me.whereareiam.tabster.common.group.config.GroupEntry;
import me.whereareiam.tabster.common.group.config.GroupsDocument;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.common.reach.DefaultCommandReach;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.exception.GroupException;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * The groups as they were read at one time, checked against each other. It never changes; a reload makes another.
 */
@Getter
final class GroupCatalog {
	/** The id of every group, sorted. */
	private final @NotNull List<String> ids;
	/** The permissions the conditions ask about, sorted. */
	private final @NotNull List<String> permissions;
	private final @NotNull List<Group> groups;

	/**
	 * Puts the files together.
	 *
	 * @param files      what each file holds, by its name
	 * @param conditions conditions of which none was read yet
	 * @throws GroupException when they do not fit together
	 */
	GroupCatalog(@NotNull Map<String, GroupsDocument> files, @NotNull GroupConditions conditions) {
		Declarations<CommandLists> lists = new Declarations<>("set");
		files.forEach((file, document) -> document.sets().forEach((name, set) -> lists.add(file, name, set)));
		CommandSets sets = new CommandSets(lists);
		sets.check();

		nameConditions(files, conditions);

		Declarations<GroupEntry> entries = new Declarations<>("group");
		GroupReading reading = new GroupReading(sets, conditions, entries);
		this.groups = files.entrySet().stream().flatMap(file -> reading.read(file.getKey(), file.getValue().groups()).stream()).toList();
		this.ids = List.copyOf(entries.all().keySet());
		this.permissions = conditions.permissions();
	}

	/**
	 * Begins to read a command of someone.
	 *
	 * @throws GroupException when a condition has no answer
	 */
	@NotNull CommandReach reach(@NotNull GroupHolder holder) {
		return DefaultCommandReach.into(rules(holder));
	}

	/**
	 * Lists the command rules of every group that counts for someone.
	 *
	 * @throws GroupException when a condition has no answer
	 */
	@NotNull List<CommandRules> rules(@NotNull GroupHolder holder) {
		return groups.stream().flatMap(group -> group.rulesOf(holder)).toList();
	}

	// Each is asked for once every one has its name, since they may use each other in any order.
	private static void nameConditions(Map<String, GroupsDocument> files, GroupConditions conditions) {
		Declarations<String> paths = new Declarations<>("condition");
		files.forEach((file, document) -> document.conditions().forEach((name, requires) -> {
			String path = file + ": conditions." + name;
			paths.add(file, name, path);
			conditions.name(name, path, requires);
		}));

		files.forEach((file, document) -> document.conditions()
				.forEach((name, requires) -> conditions.of(file + ": conditions." + name, requires)));
	}
}
