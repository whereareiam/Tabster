package me.whereareiam.tabster.platform.velocity.player;

import com.velocitypowered.api.proxy.Player;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.platform.common.player.OnlinePlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

/**
 * A player on the proxy, as the groups' conditions ask about them: their server is the one they are on, by its name in
 * Velocity's configuration.
 */
@RequiredArgsConstructor
final class ProxyPlayer implements OnlinePlayer {
	private final @NotNull Player player;
	private final @NotNull PlayerWorlds worlds;

	@Override
	public @NotNull UUID uniqueId() {
		return player.getUniqueId();
	}

	@Override
	public @NotNull String name() {
		return player.getUsername();
	}

	@Override
	public @NotNull CommandSource source() {
		return new ProxySource(player);
	}

	@Override
	public boolean hasPermission(@NotNull String permission) {
		return player.hasPermission(permission);
	}

	@Override
	public @NotNull Optional<String> world() {
		return worlds.of(player.getUniqueId());
	}

	@Override
	public @NotNull Optional<String> server() {
		return player.getCurrentServer().map(connection -> connection.getServerInfo().getName());
	}
}
