package me.whereareiam.tabster.adapter.command.definition;

import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

/**
 * One command of {@code commands.yml}, as Commandant applies it.
 */
@Getter
@NoArgsConstructor
public class CommandDefinition {
	private boolean enabled = true;
	/** The words that run it after the root; several are alternatives. */
	private @NotNull List<String> aliases = List.of();
	private @NotNull String permission = "";
	private @NotNull String description = "";
	/** How it is written: {@code {command} {alias}}, then its arguments, {@code <required>} or {@code [optional]}. */
	private @NotNull String usage = "{command} {alias}";
	/** What each argument is, by its name in the usage. */
	private @NotNull Map<String, String> arguments = Map.of();

	/**
	 * Returns the default of a command that is run by its id, with its arguments behind it, for whoever has
	 * {@code tabster.command.<id>}.
	 */
	static @NotNull CommandDefinition of(@NotNull String id, @NotNull String description, @NotNull Map<String, String> arguments) {
		CommandDefinition definition = new CommandDefinition();
		definition.aliases = List.of(id);
		definition.permission = "tabster.command." + id;
		definition.description = description;
		definition.usage += String.join("", arguments.keySet().stream().map(name -> " <" + name + ">").toList());
		definition.arguments = arguments;

		return definition;
	}
}
