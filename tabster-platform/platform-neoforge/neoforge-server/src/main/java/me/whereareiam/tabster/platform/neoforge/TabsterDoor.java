package me.whereareiam.tabster.platform.neoforge;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.tabster.platform.neoforge.player.PlayerFilter;
import org.jetbrains.annotations.NotNull;

/**
 * Where the mixins reach Tabster: the game makes them, so nothing can be handed to them. Tabster opens it as the mod is
 * made, before the server has players.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TabsterDoor {
	private static volatile PlayerFilter commands;

	/**
	 * Returns what decides about players' commands.
	 *
	 * @return the filter
	 */
	public static @NotNull PlayerFilter commands() {
		return commands;
	}

	static void open(@NotNull PlayerFilter filter) {
		commands = filter;
	}
}
