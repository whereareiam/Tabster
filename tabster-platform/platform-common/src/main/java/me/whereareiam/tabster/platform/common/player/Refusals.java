package me.whereareiam.tabster.platform.common.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.command.Answers;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.integration.statistics.CommandActivity;
import org.jetbrains.annotations.NotNull;

/**
 * Answers players whose command does not run. A hidden command and one there is not get the same answer.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class Refusals {
	private final @NotNull Answers answers;
	private final @NotNull CommandActivity activity;

	/**
	 * Tells a player that there is no such command.
	 *
	 * @param player the player
	 * @param typed  the command, with or without its slash
	 */
	public void refuse(@NotNull CommandSource player, @NotNull String typed) {
		activity.refused().increment();
		String command = typed.startsWith("/") ? typed.substring(1) : typed;

		answers.send(player, answers.messages().unknown(command));
	}
}
