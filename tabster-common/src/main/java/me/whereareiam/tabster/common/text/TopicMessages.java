package me.whereareiam.tabster.common.text;

import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.declaration.Default;
import org.jetbrains.annotations.NotNull;

/**
 * What a text is about, in a word its reader knows, {@code tabster.topic.*}.
 */
public interface TopicMessages {
	/**
	 * Returns the topic of the commands a player may use.
	 *
	 * @return the message
	 */
	@Default("Commands")
	@NotNull Message commands();
}
