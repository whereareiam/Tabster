package me.whereareiam.tabster.platform.neoforge.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Sends a player their commands anew when other groups count for them than when they were last sent: after a new
 * permission, in another world, at another hour. Nobody announces most of these, so everyone is asked about each second,
 * with their own tick: a server may tick its players side by side, and each player only where the rest of them ticks.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class CommandRefresh {
	private static final int SECOND = 20;

	private final PlayerFilter filter;

	/**
	 * Looks at a player once a second.
	 *
	 * @param event a tick of the player
	 */
	public void tick(@NotNull PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % SECOND != 0) return;

		if (filter.outdated(player)) player.server.getCommands().sendCommands(player);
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
