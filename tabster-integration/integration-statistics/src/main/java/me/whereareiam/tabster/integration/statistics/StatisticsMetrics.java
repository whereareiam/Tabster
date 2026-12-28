package me.whereareiam.tabster.integration.statistics;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.statistica.metric.MetricSet;
import me.whereareiam.tabster.group.GroupService;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Declares what Tabster sends: which Tabster runs, how many groups it has, and how many commands it refused since the last
 * submission. No name of a player, group or command leaves the server.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class StatisticsMetrics {
	private final @NotNull StatisticsPlatform platform;
	private final @NotNull GroupService groups;
	private final @NotNull CommandActivity activity;

	/**
	 * Declares the metrics Tabster sends.
	 *
	 * @return the metrics
	 */
	public @NotNull MetricSet create() {
		return MetricSet.builder()
				.string("plugin_type", platform::edition)
				.groupedMap("detailed_plugin_version", () -> version(platform.version()))
				.string("group_count", () -> String.valueOf(groups.groups().size()))
				.number("commands_refused", activity.refused())
				.build();
	}

	// The version, counted once, below whether it was released.
	private static Map<String, Map<String, Integer>> version(String version) {
		return Map.of(version.contains("-") ? "dev" : "release", Map.of(version, 1));
	}
}
