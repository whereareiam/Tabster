package me.whereareiam.tabster.platform.neoforge.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Sends a player their commands anew when other groups count for them than when they were last sent: after a new
 * permission, in another world, at another hour. Nobody announces most of these, so everyone is asked about each second.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class CommandRefresh {
	private static final int SECOND = 20;

	private final PlayerFilter filter;

	/**
	 * Looks at every player once a second.
	 *
	 * @param event a tick of the server
	 */
	public void tick(@NotNull ServerTickEvent.Post event) {
		MinecraftServer server = event.getServer();
		if (server.getTickCount() % SECOND != 0) return;

		server.getPlayerList().getPlayers().stream().filter(filter::outdated).forEach(server.getCommands()::sendCommands);
	}

	/**
	 * Forgets a player who leaves.
	 *
	 * @param event their leaving
	 */
	public void leave(@NotNull PlayerEvent.PlayerLoggedOutEvent event) {
		filter.forget(event.getEntity().getUUID());
	}
}
