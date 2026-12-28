package me.whereareiam.tabster.platform.neoforge.player;

import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.group.GroupHolder;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * A player on the server, as the groups' conditions ask about them.
 */
@RequiredArgsConstructor
final class GamePlayer implements GroupHolder {
	private final @NotNull ServerPlayer player;
	private final @NotNull NeoForgePermissions permissions;

	@Override
	public boolean hasPermission(@NotNull String permission) {
		return permissions.has(player, permission);
	}

	@Override
	public @NotNull String world() {
		return player.level().dimension().location().toString();
	}
}
