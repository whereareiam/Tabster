package me.whereareiam.tabster.common.reach;

import lombok.EqualsAndHashCode;
import me.whereareiam.tabster.command.CommandReach;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The reach into several groups together: what one of them lists, the others cannot take away.
 */
@EqualsAndHashCode
public final class DefaultCommandReach implements CommandReach {
	private final Set<GroupReach> groups;

	/**
	 * Joins the reaches into a player's groups.
	 *
	 * @param groups the reach into each
	 */
	public DefaultCommandReach(@NotNull Collection<GroupReach> groups) {
		// One that allows everything decides alone, so that all such reaches are equal.
		this.groups = groups.stream()
				.filter(GroupReach::allowsAll)
				.findAny()
				.map(Set::of)
				.orElseGet(() -> Set.copyOf(groups));
	}

	@Override
	public @NotNull CommandReach then(@NotNull String word) {
		return new DefaultCommandReach(groups.stream().flatMap(group -> group.then(word).stream()).collect(Collectors.toSet()));
	}

	@Override
	public boolean allows() {
		return groups.stream().anyMatch(GroupReach::allows);
	}

	@Override
	public boolean leadsOn() {
		return !groups.isEmpty();
	}

	@Override
	public boolean allowsAll() {
		return groups.stream().anyMatch(GroupReach::allowsAll);
	}
}
