package me.whereareiam.tabster.common.condition;

import lombok.Getter;
import lombok.NoArgsConstructor;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.tabster.group.GroupHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * {@code permission: tabster.group.staff}: holds when the player has every permission listed.
 */
final class PermissionCondition implements ConditionType.Single<GroupHolder, PermissionCondition.Settings> {
	@Override
	public @NotNull String name() {
		return "permission";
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
		return settings.permissions().stream().allMatch(holder::hasPermission) ? Outcome.pass() : Outcome.fail();
	}

	/**
	 * The condition's settings.
	 */
	@Getter
	@NoArgsConstructor
	static class Settings {
		/** The permissions the player must have. */
		private @NotNull List<String> permissions = List.of();
	}
}
