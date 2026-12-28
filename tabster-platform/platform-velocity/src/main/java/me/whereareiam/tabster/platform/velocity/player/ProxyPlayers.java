package me.whereareiam.tabster.platform.velocity.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.platform.common.player.OnlinePlayer;
import me.whereareiam.tabster.platform.common.player.OnlinePlayers;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The players on the proxy. Velocity answers about them on every thread.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class ProxyPlayers implements OnlinePlayers {
	private final @NotNull ProxyServer proxy;
	private final @NotNull PlayerWorlds worlds;

	/**
	 * Returns a player as Tabster asks about them.
	 *
	 * @param player the player
	 * @return the same player
	 */
	public @NotNull OnlinePlayer of(@NotNull Player player) {
		return new ProxyPlayer(player, worlds);
	}

	/**
	 * Finds a player by their id.
	 *
	 * @param player the id
	 * @return the player, or empty when they are not online
	 */
	public @NotNull Optional<OnlinePlayer> identified(@NotNull UUID player) {
		return proxy.getPlayer(player).map(this::of);
	}

	@Override
	public @NotNull List<OnlinePlayer> all() {
		return proxy.getAllPlayers().stream().map(this::of).toList();
	}

	@Override
	public @NotNull Optional<OnlinePlayer> named(@NotNull String name) {
		return proxy.getPlayer(name).map(this::of);
	}
}
