package me.whereareiam.tabster.command;

import org.jetbrains.annotations.NotNull;

/**
 * How far the words of a command, read one after another from its first, reach into what a player's groups list. It never
 * changes: each word leads to another one.
 *
 * <pre>{@code
 * CommandReach crew = reach.then(CommandWord.of("crew"));
 * crew.allows();                                 // false: only /crew invite is listed
 * crew.shows();                                  // true: the way to /crew invite
 * crew.then(CommandWord.of("invite")).allows();  // true
 * crew.then(CommandWord.of("admin")).leadsOn();  // false: the player is not to know of it
 * }</pre>
 *
 * <p>Where the words hold an argument without its value, a reach tells what is possible with some value.</p>
 */
public interface CommandReach {
	/**
	 * Returns the reach of a player whom nothing is kept from.
	 *
	 * @return a reach that allows and shows every word
	 */
	static @NotNull CommandReach unlimited() {
		return UnlimitedReach.INSTANCE;
	}

	/**
	 * Reads the next word.
	 *
	 * @param word the word
	 * @return the reach of the words so far and this one
	 */
	@NotNull CommandReach then(@NotNull CommandWord word);

	/**
	 * Tells whether a command that ends here may be run.
	 *
	 * @return whether a group allows the words so far
	 */
	boolean allows();

	/**
	 * Tells whether the player may run the words so far, or something that begins with them.
	 *
	 * @return whether a group allows these words or longer ones
	 */
	boolean leadsOn();

	/**
	 * Tells whether the words so far are suggested to the player, which those that work without being shown are not.
	 *
	 * @return whether a group shows these words or longer ones
	 */
	boolean shows();

	/**
	 * Tells whether everything that begins with the words so far may be run, so nothing below needs to be asked about.
	 *
	 * @return whether a group allows these words and nothing below them is left out
	 */
	boolean allowsAll();

	/**
	 * Tells whether what follows depends on the value of an argument, so that it cannot be told before the player gives it.
	 *
	 * @param argument the argument that comes next, without its value
	 * @return whether some value is listed apart from the others
	 */
	boolean dependsOnValue(@NotNull CommandWord argument);
}
