package me.whereareiam.tabster.integration.statistics;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.whereareiam.statistica.Statistica;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Tabster's statistics while the server runs. They never keep Tabster from filtering: when they cannot start, Tabster logs
 * why and carries on without them.
 */
@Slf4j(topic = "Tabster")
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class TabsterStatistics {
	/** Tabster's FastStats project. The token ships with every copy of Tabster and is not a secret. */
	private static final String FASTSTATS_TOKEN = "f285d23df69c4157aa5df0eab3d8b563";

	private final @NotNull StatisticsPlatform platform;
	private final @NotNull StatisticsMetrics metrics;
	private @Nullable Statistica statistica;

	/**
	 * Begins to send, once the server runs.
	 */
	public synchronized void start() {
		if (statistica != null) return;

		try {
			Statistica started = platform.builder().faststats(FASTSTATS_TOKEN).metrics(metrics.create()).build();
			started.start();
			statistica = started;
		} catch (RuntimeException | LinkageError failure) {
			log.warn("Usage statistics are off", failure);
		}
	}

	/**
	 * Sends no more, as the server stops.
	 */
	public synchronized void stop() {
		if (statistica == null) return;

		statistica.stop();
		statistica = null;
	}
}
