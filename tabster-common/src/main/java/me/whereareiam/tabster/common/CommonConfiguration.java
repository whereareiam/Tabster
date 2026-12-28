package me.whereareiam.tabster.common;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Named;
import me.whereareiam.configura.Configura;
import me.whereareiam.semantica.catalog.Layer;
import me.whereareiam.tabster.common.group.DefaultGroupService;
import me.whereareiam.tabster.common.settings.ConfigFiles;
import me.whereareiam.tabster.common.settings.ConfigFormat;
import me.whereareiam.tabster.common.settings.Settings;
import me.whereareiam.tabster.group.GroupService;

import java.nio.file.Path;

/**
 * Tabster without a platform: the groups and the texts. The platform binds the configuration's folder
 * ({@code @Named("configPath")}), the {@link me.whereareiam.semantica.Authority} of its Adventure and which
 * {@link me.whereareiam.tabster.common.settings.Installation} it is.
 */
public final class CommonConfiguration extends AbstractModule {
	@Override
	protected void configure() {
		bind(GroupService.class).to(DefaultGroupService.class);

		// The default texts of the libraries Tabster sends through, each a layer of its own.
		Multibinder.newSetBinder(binder(), Layer.class);
	}

	@Provides
	@Singleton
	Configura configura(@Named("configPath") Path folder) {
		return ConfigFormat.open(folder);
	}

	@Provides
	@Singleton
	Settings settings(ConfigFiles files) {
		return files.read("settings", Settings.class);
	}
}
