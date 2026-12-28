package me.whereareiam.tabster.common.text;

import me.whereareiam.semantica.declaration.Messages;
import org.jetbrains.annotations.NotNull;

/**
 * Tabster's own texts, {@code tabster.*}. Their English ships in the jar and is exported to {@code translations/en/}; other
 * languages reach a server through its network's translations, and an administrator words any text anew in the folder
 * {@code languages/} of Tabster's configuration.
 */
@Messages("tabster")
public interface TabsterMessages {
	/**
	 * Returns what the texts are about.
	 *
	 * @return the texts, {@code tabster.topic.*}
	 */
	@NotNull TopicMessages topic();

	/**
	 * Returns what players and {@code /tabster} are answered.
	 *
	 * @return the texts, {@code tabster.command.*}
	 */
	@NotNull CommandMessages command();
}
