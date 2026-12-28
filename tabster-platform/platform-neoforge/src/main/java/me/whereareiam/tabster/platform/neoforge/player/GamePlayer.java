package me.whereareiam.tabster.platform.neoforge.player;

import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.common.settings.ServerName;
import me.whereareiam.tabster.group.GroupHolder;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * A player on the server, as the groups' conditions ask about them.
 */
@RequiredArgsConstructor
final class GamePlayer implements GroupHolder {
	private final @NotNull ServerPlayer player;
	private final @NotNull NeoForgePermissions permissions;
	private final @NotNull ServerName name;

	@Override
	public boolean hasPermission(@NotNull String permission) {
		return permissions.has(player, permission);
	}

	@Override
	public @NotNull Optional<String> world() {
		return Optional.of(player.level().dimension().location().toString());
	}

	@Override
	public @NotNull Optional<String> server() {
		return name.name();
	}
}
