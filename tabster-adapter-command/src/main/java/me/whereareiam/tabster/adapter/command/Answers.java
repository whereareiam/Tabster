package me.whereareiam.tabster.adapter.command;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.MessageKind;
import me.whereareiam.tabster.common.text.CommandMessages;
import me.whereareiam.tabster.common.text.TextsProvider;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

/**
 * Answers whoever ran a command, in their language.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class Answers {
	private final @NotNull Messenger<CommandSource, Component> messenger;
	private final @NotNull TextsProvider texts;

	/**
	 * Returns what a command may answer.
	 *
	 * @return the texts
	 */
	public @NotNull CommandMessages messages() {
		return texts.messages().command();
	}

	/**
	 * Sends an answer.
	 *
	 * @param source  who ran the command
	 * @param message the answer
	 */
	public void send(@NotNull CommandSource source, @NotNull Message message) {
		messenger.send(source, message);
	}

	/**
	 * Tells why a command did not run, in one of Commandant's texts, which know no topic of Tabster's.
	 *
	 * @param source who ran the command
	 * @param text   the reason
	 */
	public void refuse(@NotNull CommandSource source, @NotNull Message text) {
		send(source, text.as(MessageKind.REFUSAL, texts.messages().topic().commands().getKey()));
	}
}
