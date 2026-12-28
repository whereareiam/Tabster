package me.whereareiam.tabster.platform.bukkit.common.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.platform.common.player.ClientFilter;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Asks Tabster about every command a player sends. What the console, a command block or {@code /execute} runs does not come
 * this way.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class PlayerListener implements Listener {
	private final @NotNull BukkitPlayers players;
	private final @NotNull ClientFilter filter;

	/**
	 * Gives a player who joined their commands.
	 *
	 * @param event their joining
	 */
	@EventHandler(priority = EventPriority.MONITOR)
	public void join(@NotNull PlayerJoinEvent event) {
		filter.welcome(players.of(event.getPlayer()));
	}

	/**
	 * Refuses a command the player's groups do not allow, before a plugin that runs commands from this event sees it.
	 *
	 * @param event their command
	 */
	@EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
	public void command(@NotNull PlayerCommandPreprocessEvent event) {
		if (!filter.admits(players.of(event.getPlayer()), event.getMessage())) event.setCancelled(true);
	}

	/**
	 * Forgets a player who leaves.
	 *
	 * @param event their leaving
	 */
	@EventHandler(priority = EventPriority.MONITOR)
	public void quit(@NotNull PlayerQuitEvent event) {
		filter.forget(event.getPlayer().getUniqueId());
	}
}
