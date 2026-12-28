package me.whereareiam.tabster.platform.velocity.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.proxy.Player;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.common.settings.Settings;
import me.whereareiam.tabster.integration.statistics.CommandActivity;
import me.whereareiam.tabster.platform.common.player.ClientFilter;
import me.whereareiam.tabster.platform.common.player.OnlinePlayer;
import me.whereareiam.tabster.platform.common.player.Refusals;
import org.jetbrains.annotations.NotNull;

/**
 * Asks Tabster about every command a player sends, the proxy's and their server's. What a plugin runs for a player does not
 * count.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class PlayerListener {
	private final @NotNull ProxyPlayers players;
	private final @NotNull PlayerWorlds worlds;
	private final @NotNull ClientFilter filter;
	private final @NotNull Refusals refusals;
	private final @NotNull CommandActivity activity;
	private final @NotNull Settings settings;

	/**
	 * Keeps the proxy from running a command the player's groups do not allow.
	 *
	 * @param event their command
	 */
	@Subscribe(priority = Short.MAX_VALUE)
	public void command(@NotNull CommandExecuteEvent event) {
		if (!(event.getCommandSource() instanceof Player sender) || !event.getResult().isAllowed()) return;
		if (event.getInvocationInfo().source() != CommandExecuteEvent.Source.PLAYER) return;

		OnlinePlayer player = players.of(sender);
		if (!filter.allows(player, event.getCommand())) event.setResult(refused(player, event.getCommand()));
	}

	/**
	 * Forgets a player who leaves.
	 *
	 * @param event their leaving
	 */
	@Subscribe
	public void leave(@NotNull DisconnectEvent event) {
		filter.forget(event.getPlayer().getUniqueId());
		worlds.forget(event.getPlayer().getUniqueId());
	}

	// Where the servers answer for themselves, one of them answers a hidden command as it answers any it does not know.
	private CommandExecuteEvent.CommandResult refused(OnlinePlayer player, String command) {
		if (settings.proxy().filter() == Settings.Filter.PROXY) {
			activity.refused().increment();

			return CommandExecuteEvent.CommandResult.forwardToServer();
		}
		refusals.refuse(player.source(), command);

		return CommandExecuteEvent.CommandResult.denied();
	}
}
