package me.whereareiam.tabster.common.condition;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.result.Outcome;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * {@code server: survival-*}: holds on the servers listed, by the name each has in its settings.
 */
@RequiredArgsConstructor
final class ServerCondition implements ConditionType.Plain<ServerCondition.Settings> {
	static final String NAME = "server";

	private final @NotNull String server;

	@Override
	public @NotNull String name() {
		return NAME;
	}

	@Override
	public @NotNull Class<Settings> settings() {
		return Settings.class;
	}

	@Override
	public @NotNull Outcome holds(@NotNull Settings settings) {
		return settings.servers().stream().anyMatch(name -> name.fits(server)) ? Outcome.pass() : Outcome.fail();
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
