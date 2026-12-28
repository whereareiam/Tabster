package me.whereareiam.tabster.integration.statistics;

import me.whereareiam.statistica.common.StatisticaBuilder;
import me.whereareiam.statistica.metric.Metric;
import me.whereareiam.statistica.metric.MetricSet;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.GroupService;
import me.whereareiam.tabster.group.model.CommandGroup;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class StatisticsMetricsTest {
	@Test
	void whatIsSentNamesNoGroupAndNoCommand() throws Exception {
		assertEquals(Map.of(
				"plugin_type", "NEOFORGE",
				"detailed_plugin_version", Map.of("release", Map.of("2.0.0", 1L)),
				"group_count", "2"
		), values("2.0.0"));
	}

	@Test
	void aDevelopmentBuildIsCountedApart() throws Exception {
		assertEquals(Map.of("dev", Map.of("2.0.0-dev.12+3293b6e", 1L)), values("2.0.0-dev.12+3293b6e").get("detailed_plugin_version"));
	}

	// Every value but the count, which starts anew with each submission.
	private static Map<String, Object> values(String version) throws Exception {
		MetricSet metrics = new StatisticsMetrics(new Edition(version), new TwoGroups(), new CommandActivity()).create();
		Map<String, Object> values = new HashMap<>();
		for (Metric<?> metric : metrics.getMetrics()) values.put(metric.getId(), metric.getSource().reader().read().value());
		assertNotNull(values.remove("commands_refused"));

		return values;
	}

	private record Edition(String version) implements StatisticsPlatform {
		@Override
		public @NotNull String edition() {
			return "NEOFORGE";
		}

		@Override
		public @NotNull StatisticaBuilder<?> builder() {
			throw new UnsupportedOperationException();
		}
	}

	private static final class TwoGroups implements GroupService {
		@Override
		public @NotNull List<CommandGroup> groups() {
			return List.of(CommandGroup.builder().id("everyone").everyone(true).build(), CommandGroup.builder().id("staff").build());
		}

		@Override
		public @NotNull CommandReach reach(@NotNull GroupHolder holder) {
			throw new UnsupportedOperationException();
		}

		@Override
		public void reload() {
			throw new UnsupportedOperationException();
		}
	}
}
