package me.whereareiam.tabster.common.group;

import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.common.condition.GroupCondition;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.group.GroupHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Stream;

/**
 * A group as it is used: what it lists, whom it counts for, and the groups inside it.
 */
@RequiredArgsConstructor
final class Group {
	private final @NotNull CommandRules rules;
	private final @NotNull List<Group> inner;
	private final @NotNull GroupCondition condition;

	/**
	 * Returns what someone gets from the group and those inside it, nothing while it does not count for them.
	 */
	@NotNull Stream<CommandRules> rulesOf(@NotNull GroupHolder holder) {
		if (!condition.holds(holder)) return Stream.empty();

		return Stream.concat(Stream.of(rules), inner.stream().flatMap(group -> group.rulesOf(holder)));
	}
}
