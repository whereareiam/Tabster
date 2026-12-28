package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

/**
 * A command someone typed, as Brigadier read it, against what their groups list.
 *
 * <p>A command that holds another, such as {@code /execute … run}, leads back to the root of the tree. The one behind it is
 * read from its own first word, so a player runs neither unless both are theirs.</p>
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class TypedCommand {
	/** Whether the player may run it. A command the server cannot read is allowed when what it could read is. */
	private final boolean allowed;
	/** The reach at the end of what was read. */
	@Getter(AccessLevel.PACKAGE)
	private final @NotNull CommandReach reach;

	/**
	 * Reads a command.
	 *
	 * @param parsed what Brigadier read of it
	 * @param start  the reach of the player's groups before a command's first word
	 * @return the command
	 */
	public static @NotNull TypedCommand of(@NotNull ParseResults<?> parsed, @NotNull CommandReach start) {
		return before(Integer.MAX_VALUE, parsed, start);
	}

	/**
	 * Reads a command as far as the words that end before a place in it, where a suggestion begins.
	 */
	static @NotNull TypedCommand before(int place, @NotNull ParseResults<?> parsed, @NotNull CommandReach start) {
		CommandReach reach = start;
		boolean begun = false;
		boolean allowed = true;

		CommandContextBuilder<?> context = parsed.getContext();
		while (context != null && context.getRange().getStart() <= place) {
			if (begun && context.getRootNode() instanceof RootCommandNode<?>) {
				allowed &= reach.allows();
				reach = start;
				begun = false;
			}

			for (ParsedCommandNode<?> read : context.getNodes()) {
				if (read.getRange().getEnd() >= place) break;

				reach = NodeWords.typed(reach, read, parsed.getReader().getString());
				begun = true;
			}

			context = context.getChild();
		}

		return new TypedCommand(allowed && unread(parsed, reach, begun).allows(), reach);
	}

	// Brigadier did not know what follows, or refused it to the player: whether it is theirs is up to the words.
	private static CommandReach unread(ParseResults<?> parsed, CommandReach reach, boolean begun) {
		String remaining = parsed.getReader().getRemaining().strip();
		if (begun && remaining.isEmpty()) return reach;

		CommandReach end = reach;
		for (String word : remaining.split("\\s+")) end = end.then(CommandWord.of(word));

		return end;
	}
}
