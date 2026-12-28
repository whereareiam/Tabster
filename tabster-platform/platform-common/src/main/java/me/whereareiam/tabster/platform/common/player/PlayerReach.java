package me.whereareiam.tabster.platform.common.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.group.GroupService;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

/**
 * How far commands reach for each player. The platform asks for it where a player may be asked about; the network, which
 * sends their commands on threads of its own, gets the last answer.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class PlayerReach {
	private final @NotNull GroupService groups;
	private final @NotNull UnaryOperator<CommandReach> scope;

	private final Map<UUID, CommandReach> known = new ConcurrentHashMap<>();

	/**
	 * Asks which groups count for a player.
	 *
	 * @param player the player
	 * @return the reach of their groups before a command's first word
	 */
	public @NotNull CommandReach now(@NotNull OnlinePlayer player) {
		CommandReach reach = scope.apply(groups.reach(player));
		known.put(player.uniqueId(), reach);

		return reach;
	}

	/**
	 * Returns the last answer about a player.
	 *
	 * @param player the player's id
	 * @return the reach, or empty when nobody asked yet
	 */
	public @NotNull Optional<CommandReach> known(@NotNull UUID player) {
		return Optional.ofNullable(known.get(player));
	}

	void forget(@NotNull UUID player) {
		known.remove(player);
	}
}
