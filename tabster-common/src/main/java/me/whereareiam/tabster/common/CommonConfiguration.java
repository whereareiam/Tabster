package me.whereareiam.tabster.common;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.merge.MergeBehavior;
import me.whereareiam.configura.type.Format;
import me.whereareiam.configura.type.UnknownFieldPolicy;
import me.whereareiam.semantica.catalog.Layer;
import me.whereareiam.tabster.common.group.DefaultGroupService;
import me.whereareiam.tabster.group.GroupService;

/**
 * Tabster without a platform: the groups and the texts. The platform binds the configuration's folder
 * ({@code @Named("configPath")}) and the {@link me.whereareiam.semantica.Authority} of its Adventure.
 */
public final class CommonConfiguration extends AbstractModule {
	@Override
	protected void configure() {
		bind(GroupService.class).to(DefaultGroupService.class);

		// The default texts of the libraries Tabster sends through, each a layer of its own.
		Multibinder.newSetBinder(binder(), Layer.class);
	}

	// A misspelled key would leave a rule out unnoticed, so a file with one is refused.
	@Provides
	@Singleton
	Configura configura() {
		return Configura.builder()
				.format(Format.YAML)
				.mergeBehavior(MergeBehavior.builder().unknownFields(UnknownFieldPolicy.REJECT).build())
				.build();
	}
}
