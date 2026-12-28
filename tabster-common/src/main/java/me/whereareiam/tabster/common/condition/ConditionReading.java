package me.whereareiam.tabster.common.condition;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.configura.Configura;
import me.whereareiam.tabster.common.settings.Installation;
import me.whereareiam.tabster.common.settings.ServerName;
import org.jetbrains.annotations.NotNull;

/**
 * Begins to read the conditions of the group files, on each start and reload anew.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class ConditionReading {
	private final @NotNull Configura configura;
	private final @NotNull ServerName name;
	private final @NotNull Installation installation;

	/**
	 * Returns conditions of which none was read yet.
	 *
	 * @return the conditions
	 */
	public @NotNull GroupConditions begin() {
		return new GroupConditions(configura.mapper(), name, installation);
	}
}
