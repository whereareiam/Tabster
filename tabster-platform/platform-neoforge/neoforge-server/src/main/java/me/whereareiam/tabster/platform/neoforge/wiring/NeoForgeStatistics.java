package me.whereareiam.tabster.platform.neoforge.wiring;

import lombok.RequiredArgsConstructor;
import me.whereareiam.statistica.common.StatisticaBuilder;
import me.whereareiam.statistica.platform.neoforge.NeoForgeStatistica;
import me.whereareiam.tabster.integration.statistics.StatisticsPlatform;
import me.whereareiam.tabster.platform.neoforge.Tabster;
import net.neoforged.fml.ModContainer;
import org.jetbrains.annotations.NotNull;

/**
 * What Tabster's statistics need from the mod.
 */
@RequiredArgsConstructor
public final class NeoForgeStatistics implements StatisticsPlatform {
	private final @NotNull Tabster mod;
	private final @NotNull ModContainer container;

	@Override
	public @NotNull String edition() {
		return "NEOFORGE";
	}

	@Override
	public @NotNull String version() {
		return container.getModInfo().getVersion().toString();
	}

	@Override
	public @NotNull StatisticaBuilder<?> builder() {
		return NeoForgeStatistica.builder(mod, container);
	}
}
