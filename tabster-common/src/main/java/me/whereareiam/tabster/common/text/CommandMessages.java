package me.whereareiam.tabster.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.MessageKind;
import me.whereareiam.semantica.declaration.Default;
import me.whereareiam.semantica.declaration.Kind;
import me.whereareiam.semantica.declaration.Topic;
import org.jetbrains.annotations.NotNull;

/**
 * What players and {@code /tabster} are answered, {@code tabster.command.*}.
 */
@Topic("tabster.topic.commands")
public interface CommandMessages {
	/**
	 * Tells a player that a command is not theirs, in the same words whether it is hidden from them or there is none.
	 *
	 * @param command the command they typed, without its slash
	 * @return the message
	 */
	@Kind(MessageKind.REFUSAL)
	@Default("You have <bad>no command</bad> called <command>/{command}</command>.")
	@NotNull Message unknown(@NotNull String command);

	/**
	 * Returns what {@code /tabster reload} answers.
	 *
	 * @return the texts, {@code tabster.command.reload.*}
	 */
	@NotNull Reload reload();

	/**
	 * Returns what {@code /tabster hidden} answers.
	 *
	 * @return the texts, {@code tabster.command.hidden.*}
	 */
	@NotNull Hidden hidden();

	/**
	 * What {@code /tabster reload} answers.
	 */
	interface Reload {
		/**
		 * Tells that the groups were read again.
		 *
		 * @param groups how many there are
		 * @return the message
		 */
		@Kind(MessageKind.ANSWER)
		@Default("There {groups, plural, one {is <number>#</number> group} other {are <number>#</number> groups}} now, and every "
				+ "player has <good>their commands</good>.")
		@NotNull Message done(int groups);

		/**
		 * Tells that nobody can be given some of the permissions the groups ask about yet.
		 *
		 * @param permissions the permissions
		 * @return the message
		 */
		@Kind(MessageKind.WARNING)
		@Default("Nobody can be given these permissions <warn>before a restart</warn>, since the server learns of new ones as it starts: "
				+ "<name>{permissions}</name>")
		@NotNull Message awaitingRestart(@NotNull String permissions);

		/**
		 * Tells why the groups stay as they were.
		 *
		 * @param reason the file and what is wrong with it
		 * @return the message
		 */
		@Kind(MessageKind.REFUSAL)
		@Default("The groups are <bad>not reloaded</bad>: <soft>{reason}</soft>")
		@NotNull Message failed(@NotNull String reason);
	}

	/**
	 * What {@code /tabster hidden} answers.
	 */
	interface Hidden {
		/**
		 * Lists what a player does not see.
		 *
		 * @param player   the player
		 * @param count    how many commands
		 * @param commands the commands, each with its slash
		 * @return the message
		 */
		@Kind(MessageKind.ANSWER)
		@Default("Hidden from <player>{player}</player>, {count, plural, one {<number>#</number> command} other {<number>#</number> "
				+ "commands}}: <command>{commands}</command>")
		@NotNull Message list(@NotNull String player, int count, @NotNull String commands);

		/**
		 * Tells that a player sees every command the server lets them use.
		 *
		 * @param player the player
		 * @return the message
		 */
		@Kind(MessageKind.ANSWER)
		@Default("There is <good>nothing hidden</good> from <player>{player}</player>.")
		@NotNull Message none(@NotNull String player);

		/**
		 * Tells that a player is not here.
		 *
		 * @param player the name that was given
		 * @return the message
		 */
		@Kind(MessageKind.REFUSAL)
		@Default("The player <player>{player}</player> is <bad>not online</bad>.")
		@NotNull Message offline(@NotNull String player);
	}
}
