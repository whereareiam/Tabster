package me.whereareiam.tabster.common.condition;

import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.tabster.group.GroupHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * {@code world: "*:the_nether"}: holds while the player is in one of the worlds listed.
 */
final class WorldCondition implements ConditionType.Single<GroupHolder, WorldCondition.Settings> {
	@Override
	public @NotNull String name() {
		return "world";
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
		return settings.worlds().stream().anyMatch(world -> world.fits(holder.world())) ? Outcome.pass() : Outcome.fail();
	}

	/**
	 * The condition's settings.
	 */
	@Getter
	@NoArgsConstructor
	static class Settings {
		/** The worlds, any of which will do. */
		private @NotNull List<NamePattern> worlds = List.of();
	}
}
