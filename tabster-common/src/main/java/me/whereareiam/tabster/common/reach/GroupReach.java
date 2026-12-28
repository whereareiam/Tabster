package me.whereareiam.tabster.common.reach;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * How far a command reaches into one group, apart from what any group blocks.
 */
@EqualsAndHashCode
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class GroupReach {
	private final RuleProgress commands;
	private final RuleProgress except;
	private final RuleProgress unlisted;
	// The unlisted commands again, followed only as far as they are sure: they allow where they might fit, and hide where they do.
	private final RuleProgress hidden;

	/**
	 * Begins before a command's first word.
	 *
	 * @param rules what the group lists
	 * @return the reach into it
	 */
	public static @NotNull GroupReach into(@NotNull CommandRules rules) {
		RuleProgress unlisted = RuleProgress.start(rules.unlisted());

		return new GroupReach(RuleProgress.start(rules.commands()), RuleProgress.start(rules.except()), unlisted, unlisted);
	}

	/**
	 * Reads the next word; empty when nothing the group allows begins with the words so far.
	 */
	@NotNull Optional<GroupReach> then(@NotNull CommandWord word) {
		GroupReach next = new GroupReach(commands.possibly(word), except.taking(word), unlisted.possibly(word), hidden.surely(word));
		if (next.except.reached()) return Optional.empty();

		return next.commands.leadsOn() || next.unlisted.leadsOn() ? Optional.of(next) : Optional.empty();
	}

	/**
	 * Tells whether the group allows the words so far.
	 */
	boolean allows() {
		return commands.reached() || unlisted.reached();
	}

	/**
	 * Tells whether the group suggests the words so far.
	 */
	boolean shows() {
		return commands.leadsOn() && !hidden.reached();
	}

	/**
	 * Tells whether the group allows the words so far with everything below them.
	 */
	boolean allowsAll() {
		return allows() && !except.leadsOn();
	}

	/**
	 * Tells whether the group also shows all of it, so that no other group can add anything.
	 */
	boolean showsAll() {
		return commands.reached() && !except.leadsOn() && !hidden.leadsOn();
	}

	/**
	 * Tells whether a rule of the group fits some values of an argument and not others.
	 */
	boolean dependsOnValue(@NotNull CommandWord argument) {
		return commands.dependsOnValue(argument) || except.dependsOnValue(argument) || unlisted.dependsOnValue(argument);
	}
}
