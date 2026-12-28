package me.whereareiam.tabster.platform.bukkit.common.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.common.settings.ServerName;
import me.whereareiam.tabster.platform.common.player.OnlinePlayer;
import me.whereareiam.tabster.platform.common.player.OnlinePlayers;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * The players on the server. Its own thread asks about them.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class BukkitPlayers implements OnlinePlayers {
	private final @NotNull Server server;
	private final @NotNull Audiences audiences;
	private final @NotNull ServerName name;

	/**
	 * Returns a player as Tabster asks about them.
	 *
	 * @param player the player
	 * @return the same player
	 */
	public @NotNull OnlinePlayer of(@NotNull Player player) {
		return new BukkitPlayer(player, source(player), name);
	}

	/**
	 * Returns whoever runs a command as Tabster answers them.
	 *
	 * @param sender whoever runs it
	 * @return the source
	 */
	public @NotNull BukkitSource source(@NotNull CommandSender sender) {
		return new BukkitSource(sender, audiences.of(sender));
	}

	@Override
	public @NotNull List<OnlinePlayer> all() {
		return server.getOnlinePlayers().stream().map(this::of).toList();
	}

	@Override
	public @NotNull Optional<OnlinePlayer> named(@NotNull String name) {
		return Optional.ofNullable(server.getPlayerExact(name)).map(this::of);
	}
}
