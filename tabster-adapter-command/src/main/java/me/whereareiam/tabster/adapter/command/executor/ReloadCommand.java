package me.whereareiam.tabster.adapter.command.executor;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.commandant.annotation.Definition;
import me.whereareiam.tabster.adapter.command.Answers;
import me.whereareiam.tabster.adapter.command.CommandSource;
import me.whereareiam.tabster.command.PlayerCommands;
import me.whereareiam.tabster.group.GroupPermissions;
import me.whereareiam.tabster.group.GroupService;
import me.whereareiam.tabster.group.exception.GroupException;
import org.incendo.cloud.annotations.Command;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * {@code /tabster reload}: reads the groups again and sends every player their commands.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class ReloadCommand {
	private final @NotNull Answers answers;
	private final @NotNull GroupService groups;
	private final @NotNull GroupPermissions permissions;
	private final @NotNull PlayerCommands players;

	/**
	 * Runs the command.
	 *
	 * @param sender who ran it
	 */
	@Definition("reload")
	@Command("tabster reload")
	public void reload(@NotNull CommandSource sender) {
		try {
			groups.reload();
		} catch (GroupException exception) {
			answers.send(sender, answers.messages().reload().failed(exception.getMessage()));
			return;
		}

		players.refresh();
		answers.send(sender, answers.messages().reload().done(groups.groups().size()));

		List<String> awaiting = permissions.awaitingRestart();
		if (!awaiting.isEmpty()) answers.send(sender, answers.messages().reload().awaitingRestart(String.join(", ", awaiting)));
	}
}
