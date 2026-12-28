package me.whereareiam.tabster.common.condition.place;

import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.tabster.group.GroupHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * {@code server: survival-*}: holds while the player is on one of the servers listed.
 */
public final class ServerCondition implements ConditionType.Single<GroupHolder, ServerCondition.Settings> {
	public static final String NAME = "server";

	@Override
	public @NotNull String name() {
		return NAME;
	}

	@Override
	public @NotNull Class<GroupHolder> subject() {
		return GroupHolder.class;
	}

	@Override
	public @NotNull Class<Settings> settings() {
		return Settings.class;
	}

	@Override
	public @NotNull Outcome holds(@NotNull GroupHolder holder, @NotNull Settings settings) {
		return NamePattern.anyFits(settings.servers(), holder.server()) ? Outcome.pass() : Outcome.fail();
	}

	/**
	 * The condition's settings.
	 */
	@Getter
	@NoArgsConstructor
	static class Settings {
		/** The servers, any of which will do. */
		private @NotNull List<NamePattern> servers = List.of();
	}
}
