package me.whereareiam.tabster.common.group.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.tabster.common.reach.CommandRule;
import me.whereareiam.tabster.common.reach.CommandRules;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The four lists of commands a set and a group have.
 */
@Getter
@NoArgsConstructor
public class CommandLists {
	/** The names of the sets whose lists are added to these. */
	private @NotNull List<String> includes = List.of();
	private @NotNull List<CommandEntry> commands = List.of();
	private @NotNull List<CommandEntry> except = List.of();
	private @NotNull List<CommandEntry> unlisted = List.of();
	private @NotNull List<CommandEntry> blocked = List.of();

	/**
	 * Returns what the lists say, without the sets they include.
	 *
	 * @return the rules
	 */
	public @NotNull CommandRules rules() {
		return CommandRules.builder()
				.commands(rules(commands))
				.except(rules(except))
				.unlisted(rules(unlisted))
				.blocked(rules(blocked))
				.build();
	}

	private static List<CommandRule> rules(List<CommandEntry> entries) {
		return entries.stream().map(CommandEntry::rule).toList();
	}
}
