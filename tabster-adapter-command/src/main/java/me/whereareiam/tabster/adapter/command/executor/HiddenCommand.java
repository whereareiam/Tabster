package me.whereareiam.tabster.adapter.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.semantica.Message;
import me.whereareiam.tabster.adapter.command.Answers;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.command.PlayerCommands;
import me.whereareiam.tabster.common.text.CommandMessages;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.suggestion.Suggestions;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Collectors;

/**
 * {@code /tabster hidden <player>}: the commands the server would let a player use and none of their groups lists, such as
 * those of a mod that is new.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class HiddenCommand {
	private final @NotNull Answers answers;
	private final @NotNull PlayerCommands players;

	/**
	 * Runs the command.
	 *
	 * @param sender who ran it
	 * @param player the player's name
	 */
	@Definition("hidden")
	@Command("tabster hidden <player>")
	public void list(@NotNull CommandSource sender, @Argument(value = "player", suggestions = "online") @NotNull String player) {
		CommandMessages.Hidden messages = answers.messages().hidden();

		answers.send(sender, players.hiddenFrom(player)
				.map(commands -> commands.isEmpty() ? messages.none(player) : listed(messages, player, commands))
				.orElseGet(() -> messages.offline(player)));
	}

	/**
	 * Suggests whom to ask about.
	 *
	 * @return the players who are online
	 */
	@Suggestions("online")
	public @NotNull List<String> online() {
		return players.online();
	}

	private static Message listed(CommandMessages.Hidden messages, String player, List<String> commands) {
		return messages.list(player, commands.size(), commands.stream().map(command -> "/" + command).collect(Collectors.joining(", ")));
	}
}
