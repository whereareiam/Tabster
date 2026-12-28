package me.whereareiam.tabster.common.group;

import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.reach.DefaultCommandReach;
import me.whereareiam.tabster.common.reach.GroupReach;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.exception.GroupException;
import me.whereareiam.tabster.group.model.CommandGroup;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The groups as they were read at one time, checked against each other. It never changes; a reload makes another.
 */
final class GroupCatalog {
	private static final Pattern NO_WORD = Pattern.compile("\\s*/?\\s*");

	private final Map<String, CommandGroup> groups = new TreeMap<>();
	private final Map<String, GroupReach> reaches;

	/**
	 * Gathers the groups.
	 *
	 * @throws GroupException when a group lists an empty command or includes a group there is none of
	 */
	GroupCatalog(@NotNull Collection<CommandGroup> groups) {
		groups.forEach(group -> this.groups.put(group.id(), group));
		groups.forEach(this::check);
		this.reaches = groups.stream().collect(Collectors.toUnmodifiableMap(CommandGroup::id, GroupReach::into));
	}

	@NotNull List<CommandGroup> groups() {
		return List.copyOf(groups.values());
	}

	@NotNull CommandReach reach(@NotNull GroupHolder holder) {
		return new DefaultCommandReach(heldBy(holder).stream().map(reaches::get).toList());
	}

	// The groups someone has, with all those include, each once however the groups include each other.
	private Set<String> heldBy(GroupHolder holder) {
		Set<String> held = new LinkedHashSet<>();
		Deque<String> found = new ArrayDeque<>();
		groups.values().stream().filter(group -> group.everyone() || holder.holds(group)).map(CommandGroup::id).forEach(found::add);

		while (!found.isEmpty()) {
			String id = found.remove();
			if (held.add(id)) found.addAll(groups.get(id).includes());
		}

		return held;
	}

	private void check(CommandGroup group) {
		for (String included : group.includes())
			if (!groups.containsKey(included))
				throw new GroupException("The group " + group.id() + " includes " + included + ", which there is no file of");

		requireWords(group, group.commands());
		requireWords(group, group.except());
	}

	private static void requireWords(CommandGroup group, List<String> commands) {
		for (String command : commands)
			if (command == null || NO_WORD.matcher(command).matches())
				throw new GroupException("The group " + group.id() + " lists an empty command");
	}
}
