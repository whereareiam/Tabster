package me.whereareiam.tabster.adapter.command.definition;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * {@code commands.yml}: the root of Tabster's commands and each command below it, by the id its executor names
 * ({@code @Definition}). A change takes effect on the next start.
 */
@Getter
@NoArgsConstructor
public class CommandsConfig {
	/** The words that start every command. */
	private @NotNull List<String> root = List.of("tabster");
	private @NotNull Map<String, CommandDefinition> commands = defaults();

	/**
	 * Lists the permissions of the commands that are enabled.
	 *
	 * @return the permissions, each once
	 */
	public @NotNull List<String> permissions() {
		return commands.values().stream()
				.filter(CommandDefinition::enabled)
				.map(CommandDefinition::permission)
				.filter(permission -> !permission.isBlank())
				.distinct()
				.toList();
	}

	private static Map<String, CommandDefinition> defaults() {
		Map<String, CommandDefinition> commands = new LinkedHashMap<>();
		commands.put("reload", CommandDefinition.of("reload", "Reads the groups again and sends every player their commands", Map.of()));
		commands.put("hidden", CommandDefinition.of("hidden", "Lists the commands a player could use and does not see",
				Map.of("player", "A player who is online")));

		return commands;
	}
}
