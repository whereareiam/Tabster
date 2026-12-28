package me.whereareiam.tabster.platform.velocity.wiring;

import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;
import lombok.RequiredArgsConstructor;
import me.whereareiam.statistica.common.StatisticaBuilder;
import me.whereareiam.statistica.platform.velocity.VelocityStatistica;
import me.whereareiam.tabster.integration.statistics.StatisticsPlatform;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.nio.file.Path;

/**
 * What Tabster's statistics need from the plugin.
 */
@RequiredArgsConstructor
final class VelocityStatistics implements StatisticsPlatform {
	private final @NotNull ProxyServer proxy;
	private final @NotNull PluginContainer plugin;
	private final @NotNull Logger logger;
	private final @NotNull Path folder;

	@Override
	public @NotNull String edition() {
		return "VELOCITY";
	}

	@Override
	public @NotNull String version() {
		return plugin.getDescription().getVersion().orElseThrow();
	}

	@Override
	public @NotNull StatisticaBuilder<?> builder() {
		return VelocityStatistica.builder(plugin, proxy, logger, folder);
	}
}
