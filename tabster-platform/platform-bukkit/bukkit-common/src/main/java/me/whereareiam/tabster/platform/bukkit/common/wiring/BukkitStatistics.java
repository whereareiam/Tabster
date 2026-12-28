package me.whereareiam.tabster.platform.bukkit.common.wiring;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.statistica.common.StatisticaBuilder;
import me.whereareiam.statistica.platform.bukkit.BukkitStatistica;
import me.whereareiam.tabster.integration.statistics.StatisticsPlatform;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

/**
 * What Tabster's statistics need from the plugin.
 */
@RequiredArgsConstructor
final class BukkitStatistics implements StatisticsPlatform {
	private final @NotNull Plugin plugin;
	@Getter
	private final @NotNull String edition;

	@Override
	public @NotNull String version() {
		return plugin.getDescription().getVersion();
	}

	@Override
	public @NotNull StatisticaBuilder<?> builder() {
		return BukkitStatistica.builder(plugin);
	}
}
