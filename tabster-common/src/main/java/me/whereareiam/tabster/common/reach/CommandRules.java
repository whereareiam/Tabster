package me.whereareiam.tabster.common.reach;

import lombok.Builder;
import lombok.Singular;
import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * What a group lists.
 */
@Value
@Builder(toBuilder = true)
public class CommandRules {
	/** The commands it allows and shows. */
	@Singular
	@NotNull Set<CommandRule> commands;
	/** What it leaves out of its own commands; another group may still allow it. */
	@Singular("except")
	@NotNull Set<CommandRule> except;
	/** The commands it allows without showing them. */
	@Singular("unlisted")
	@NotNull Set<CommandRule> unlisted;
	/** The commands it takes away, whichever group allows them. */
	@Singular("blocked")
	@NotNull Set<CommandRule> blocked;

	/**
	 * Adds what another lists.
	 *
	 * @param others the other's lists
	 * @return both together
	 */
	public @NotNull CommandRules with(@NotNull CommandRules others) {
		return toBuilder()
				.commands(others.commands)
				.except(others.except)
				.unlisted(others.unlisted)
				.blocked(others.blocked)
				.build();
	}
}
