package me.whereareiam.tabster.adapter.command.definition;

import me.whereareiam.commandant.adapter.DefinitionAdapter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * Lets Commandant read a {@link CommandDefinition}.
 */
public final class CommandDefinitionAdapter implements DefinitionAdapter<CommandDefinition> {
	@Override
	public boolean isEnabled(@NotNull CommandDefinition definition) {
		return definition.enabled();
	}

	@Override
	public @NotNull List<String> getAliases(@NotNull CommandDefinition definition) {
		return definition.aliases();
	}

	@Override
	public @NotNull String getPermission(@NotNull CommandDefinition definition) {
		return definition.permission();
	}

	@Override
	public @NotNull String getDescription(@NotNull CommandDefinition definition) {
		return definition.description();
	}

	@Override
	public @NotNull String getUsage(@NotNull CommandDefinition definition) {
		return definition.usage();
	}

	@Override
	public @Nullable Cooldown getCooldown(@NotNull CommandDefinition definition) {
		return null;
	}

	@Override
	public @NotNull Map<String, String> getArguments(@NotNull CommandDefinition definition) {
		return definition.arguments();
	}
}
