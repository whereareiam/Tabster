package me.whereareiam.tabster.integration.statistics;

import me.whereareiam.statistica.common.StatisticaBuilder;
import org.jetbrains.annotations.NotNull;

/**
 * What a platform provides for Tabster's statistics.
 */
public interface StatisticsPlatform {
	/**
	 * Names the edition of Tabster that runs.
	 *
	 * @return the platform, such as {@code NEOFORGE}
	 */
	@NotNull String edition();

	/**
	 * Tells which version of Tabster runs.
	 *
	 * @return the version, such as {@code 2.0.0} or {@code 2.0.0-dev.12+3293b6e}
	 */
	@NotNull String version();

	/**
	 * Starts the configuration of the statistics on this platform.
	 *
	 * @return a new builder
	 */
	@NotNull StatisticaBuilder<?> builder();
}
