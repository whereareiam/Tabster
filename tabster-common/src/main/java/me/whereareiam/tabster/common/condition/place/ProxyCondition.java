package me.whereareiam.tabster.common.condition.place;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.result.Outcome;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * {@code proxy: eu-*}: holds on the proxies listed, by the name each has in its settings, and on no server.
 */
@RequiredArgsConstructor
public final class ProxyCondition implements ConditionType.Plain<ProxyCondition.Settings> {
	public static final String NAME = "proxy";

	private final @NotNull Optional<String> proxy;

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
		return NamePattern.anyFits(settings.proxies(), proxy) ? Outcome.pass() : Outcome.fail();
	}

	/**
	 * The condition's settings.
	 */
	@Getter
	@NoArgsConstructor
	static class Settings {
		/** The proxies, any of which will do. */
		private @NotNull List<NamePattern> proxies = List.of();
	}
}
