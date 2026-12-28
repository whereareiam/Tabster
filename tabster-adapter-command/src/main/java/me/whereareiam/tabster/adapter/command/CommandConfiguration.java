package me.whereareiam.tabster.adapter.command;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.ProvidesIntoSet;
import me.whereareiam.commandant.message.CommandantMessages;
import me.whereareiam.configura.Configura;
import me.whereareiam.semantica.catalog.Layer;
import me.whereareiam.semantica.source.file.ClasspathSource;
import me.whereareiam.tabster.adapter.command.definition.CommandsConfig;
import me.whereareiam.tabster.common.settings.ConfigFiles;

/**
 * Tabster's own commands. The platform binds Cloud's command manager they are registered with and the messenger that
 * answers.
 */
public final class CommandConfiguration extends AbstractModule {
	@Provides
	@Singleton
	CommandsConfig commands(ConfigFiles files) {
		return files.read("commands", CommandsConfig.class);
	}

	// Why a command failed, in Commandant's words.
	@ProvidesIntoSet
	Layer commandantTexts(Configura configura) {
		return Layer.of(ClasspathSource.of(CommandantMessages.class, configura), Layer.DEFAULTS);
	}
}
