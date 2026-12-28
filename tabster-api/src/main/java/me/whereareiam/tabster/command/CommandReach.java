package me.whereareiam.tabster.command;

import org.jetbrains.annotations.NotNull;

/**
 * How far the words of a command, read one after another from its first, reach into what a player's groups list. It never
 * changes: each word leads to another one.
 *
 * <pre>{@code
 * CommandReach crew = reach.then("crew");
 * crew.allows();                 // false: only /crew invite is listed
 * crew.leadsOn();                // true: something below /crew is
 * crew.then("invite").allows();  // true
 * crew.then("admin").leadsOn();  // false: the player is not to know of it
 * }</pre>
 *
 * <p>An argument is the word {@code <name>}, by the name the command gives it, where a platform reads commands as a tree;
 * where it reads them as text, it is what the player typed.</p>
 */
public interface CommandReach {
	/**
	 * Reads the next word.
	 *
	 * @param word the word, without the slash of a command's first
	 * @return the reach of the words so far and this one
	 */
	@NotNull CommandReach then(@NotNull String word);

	/**
	 * Tells whether a command that ends here may be run.
	 *
	 * @return whether a group lists the words so far
	 */
	boolean allows();

	/**
	 * Tells whether the player may see the words so far, since they may run them or something that begins with them.
	 *
	 * @return whether a group lists these words or longer ones
	 */
	boolean leadsOn();

	/**
	 * Tells whether everything that begins with the words so far may be run, so nothing below needs to be asked about.
	 *
	 * @return whether a group lists these words and takes nothing below them out
	 */
	boolean allowsAll();
}
