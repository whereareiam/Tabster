package me.whereareiam.tabster.common.group;

import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.common.group.config.CommandLists;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.group.exception.GroupException;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Adds the sets some lists include to them, and the sets those include.
 */
@RequiredArgsConstructor
final class CommandSets {
	private final @NotNull Declarations<CommandLists> sets;

	/**
	 * Checks every set, those no group includes among them.
	 *
	 * @throws GroupException when one includes a set there is none of, or itself
	 */
	void check() {
		sets.all().forEach((name, set) -> {
			Set<String> within = new LinkedHashSet<>(Set.of(name));
			resolve(sets.place(name), set, within);
		});
	}

	/**
	 * Returns what lists say together with their sets.
	 *
	 * @param owner whose lists they are, for an error
	 * @param lists the lists
	 * @throws GroupException when they include a set there is none of
	 */
	@NotNull CommandRules resolve(@NotNull String owner, @NotNull CommandLists lists) {
		return resolve(owner, lists, new LinkedHashSet<>());
	}

	private CommandRules resolve(String owner, CommandLists lists, Set<String> within) {
		CommandRules rules = lists.rules();
		for (String name : lists.includes()) {
			CommandLists set = sets.find(name)
					.orElseThrow(() -> new GroupException(owner + " includes the set " + name + ", which there is none of"));
			if (!within.add(name)) throw new GroupException(owner + " includes itself: " + String.join(" > ", within) + " > " + name);

			rules = rules.with(resolve(sets.place(name), set, within));
			within.remove(name);
		}

		return rules;
	}
}
