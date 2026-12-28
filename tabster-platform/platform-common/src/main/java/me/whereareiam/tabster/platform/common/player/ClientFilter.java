package me.whereareiam.tabster.platform.common.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.command.PlayerCommands;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Decides about players' commands by what the server tells their clients, on a platform that lets Tabster see no more.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class ClientFilter implements PlayerCommands {
	private final @NotNull OnlinePlayers players;
	private final @NotNull PlayerReach reach;
	private final @NotNull ClientCommands clients;
	private final @NotNull Refusals refusals;

	/**
	 * Tells whether a player may run a command they sent, and tells them when they may not.
	 *
	 * @param player the player
	 * @param typed  the command, with or without its slash
	 * @return whether the platform may run it
	 */
	public boolean admits(@NotNull OnlinePlayer player, @NotNull String typed) {
		if (allows(player, typed)) return true;

		refusals.refuse(player.source(), typed);

		return false;
	}

	/**
	 * Tells whether a player may run a command they sent.
	 *
	 * @param player the player
	 * @param typed  the command, with or without its slash
	 * @return whether their groups allow it
	 */
	public boolean allows(@NotNull OnlinePlayer player, @NotNull String typed) {
		return clients.of(player.uniqueId()).allows(typed, reach.now(player));
	}

	/**
	 * Gives a player who joined the commands their groups show, which they get no earlier than somebody can be asked about
	 * them.
	 *
	 * @param player the player
	 */
	public void welcome(@NotNull OnlinePlayer player) {
		reach.now(player);
		clients.send(player.uniqueId());
	}

	/**
	 * Sends commands to everyone whose client knows others than they have by now: after a new permission, in another world,
	 * at another hour. Nobody announces most of these, so a platform calls this each second.
	 */
	public void update() {
		for (OnlinePlayer player : players.all())
			if (clients.outdated(player.uniqueId(), reach.now(player))) clients.send(player.uniqueId());
	}

	/**
	 * Forgets a player who left.
	 *
	 * @param player the player's id
	 */
	public void forget(@NotNull UUID player) {
		reach.forget(player);
		clients.forget(player);
	}

	@Override
	public void refresh() {
		players.all().forEach(this::welcome);
	}

	@Override
	public @NotNull Optional<List<String>> hiddenFrom(@NotNull String player) {
		return players.named(player).map(found -> clients.of(found.uniqueId()).hidden(reach.now(found)));
	}

	@Override
	public @NotNull List<String> online() {
		return players.all().stream().map(OnlinePlayer::name).toList();
	}
}
