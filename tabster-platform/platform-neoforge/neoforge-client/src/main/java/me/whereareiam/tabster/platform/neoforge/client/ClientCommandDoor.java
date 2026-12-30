package me.whereareiam.tabster.platform.neoforge.client;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Where the client mixins reach {@link ClientCommandFilter}: the game makes them, so nothing can be handed to them.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ClientCommandDoor {
	private static volatile ClientCommandFilter filter = new ClientCommandFilter();

	/**
	 * Returns the active client command filter.
	 *
	 * @return the filter
	 */
	public static @NotNull ClientCommandFilter filter() {
		return filter;
	}

	static void open(@NotNull ClientCommandFilter next) {
		filter = next;
	}
}
