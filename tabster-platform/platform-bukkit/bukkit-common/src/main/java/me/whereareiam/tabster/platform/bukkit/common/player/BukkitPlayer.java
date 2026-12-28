package me.whereareiam.tabster.platform.bukkit.common.player;

import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.common.settings.ServerName;
import me.whereareiam.tabster.platform.common.player.OnlinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

/**
 * A player on the server, as the groups' conditions ask about them.
 */
@RequiredArgsConstructor
final class BukkitPlayer implements OnlinePlayer {
	private final @NotNull Player player;
	private final @NotNull CommandSource source;
	private final @NotNull ServerName name;

	@Override
	public @NotNull UUID uniqueId() {
		return player.getUniqueId();
	}

	@Override
	public @NotNull String name() {
		return player.getName();
	}

	@Override
	public @NotNull CommandSource source() {
		return source;
	}

	@Override
	public boolean hasPermission(@NotNull String permission) {
		return player.hasPermission(permission);
	}

	@Override
	public @NotNull Optional<String> world() {
		return Optional.of(player.getWorld().getKey().toString());
	}

	@Override
	public @NotNull Optional<String> server() {
		return name.name();
	}
}
