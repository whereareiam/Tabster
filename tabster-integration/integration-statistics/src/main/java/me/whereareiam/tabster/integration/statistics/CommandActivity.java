package me.whereareiam.tabster.integration.statistics;

import com.google.inject.Singleton;
import lombok.Getter;
import me.whereareiam.statistica.metric.Counter;
import org.jetbrains.annotations.NotNull;

/**
 * Counts what Tabster does with the commands players send, never which command or whose.
 */
@Getter
@Singleton
public final class CommandActivity {
	/** The commands players sent and may not run. */
	private final @NotNull Counter refused = new Counter();
}
