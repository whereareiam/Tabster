package me.whereareiam.tabster.platform.neoforge.wiring;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import me.whereareiam.commandant.neoforge.CommandHandOver;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.platform.neoforge.player.GameSource;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.common.NeoForge;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.neoforge.NeoForgeServerCommandManager;

/**
 * Cloud's command manager on the server. Commands run on its thread, which owns the players they are about.
 */
final class ManagerConfiguration extends AbstractModule {
	@Provides
	@Singleton
	CommandManager<CommandSource> manager() {
		NeoForgeServerCommandManager<CommandSource> manager = new NeoForgeServerCommandManager<>(
				ExecutionCoordinator.simpleCoordinator(), SenderMapper.create(GameSource::new, ManagerConfiguration::stack));
		CommandHandOver.register(manager, NeoForge.EVENT_BUS);

		return manager;
	}

	private static CommandSourceStack stack(CommandSource source) {
		return ((GameSource) source).stack();
	}
}
