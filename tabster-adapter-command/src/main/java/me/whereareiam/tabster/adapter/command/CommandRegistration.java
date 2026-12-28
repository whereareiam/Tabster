package me.whereareiam.tabster.adapter.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.AnnotatedCommands;
import me.whereareiam.commandant.Commandant;
import me.whereareiam.commandant.exception.ExceptionHandlerRegistrar;
import me.whereareiam.commandant.key.CommandantKeys;
import me.whereareiam.tabster.adapter.command.definition.CommandDefinition;
import me.whereareiam.tabster.adapter.command.definition.CommandDefinitionAdapter;
import me.whereareiam.tabster.adapter.command.definition.CommandsConfig;
import me.whereareiam.tabster.adapter.command.executor.HiddenCommand;
import me.whereareiam.tabster.adapter.command.executor.ReloadCommand;
import org.incendo.cloud.Command;
import org.incendo.cloud.CommandManager;
import org.jetbrains.annotations.NotNull;

/**
 * Registers {@code /tabster} with the platform's Cloud command manager, each command shaped by its definition in
 * {@code commands.yml}.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class CommandRegistration {
	private final @NotNull CommandManager<CommandSource> manager;
	private final @NotNull CommandsConfig config;
	private final @NotNull Answers answers;
	private final @NotNull HiddenCommand hidden;
	private final @NotNull ReloadCommand reload;

	/**
	 * Registers the commands.
	 */
	public void register() {
		CommandDefinitionAdapter adapter = new CommandDefinitionAdapter();
		for (Command<CommandSource> command : AnnotatedCommands.of(manager, CommandSource.class).parse(hidden, reload)) {
			String id = command.commandMeta().optional(CommandantKeys.DEFINITION_ID)
					.orElseThrow(() -> new IllegalStateException("A command of Tabster has no @Definition: " + command));
			CommandDefinition definition = config.commands().get(id);
			if (definition == null) throw new IllegalStateException("commands.yml has no command " + id);

			Commandant.process(command, manager).withDefinition(definition, adapter, config.root()).register();
		}

		ExceptionHandlerRegistrar.register(manager, answers::refuse);
	}
}
