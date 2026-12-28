package me.whereareiam.tabster.adapter.brigadier.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.tree.RootCommandNode;
import me.whereareiam.tabster.adapter.brigadier.CommandTree;
import me.whereareiam.tabster.adapter.brigadier.HiddenCommands;
import me.whereareiam.tabster.adapter.brigadier.ListedSuggestions;
import me.whereareiam.tabster.adapter.brigadier.TypedCommand;
import me.whereareiam.tabster.command.CommandReach;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/**
 * The commands a server tells one player's client of, before Tabster takes any away. A platform that shows Tabster no more
 * than these has a player's commands read, completed and filtered against them.
 *
 * @param <S> who runs the tree's commands
 */
public final class SentCommands<S> {
	private static final char SLASH = '/';

	private final RootCommandNode<S> root;
	private final CommandDispatcher<S> reader;

	/**
	 * Keeps a copy of a tree, which whoever changes the tree afterwards does not change.
	 *
	 * @param sent the root of the server's tree
	 */
	public SentCommands(@NotNull RootCommandNode<S> sent) {
		this.root = CommandTree.listed(sent, CommandReach.unlimited());
		this.reader = new CommandDispatcher<>(CommandTree.copied(root, SourceFreeArgument::builder));
	}

	/**
	 * Copies what a player's groups show below another root.
	 *
	 * @param target the root, without children
	 * @param reach  the reach of the player's groups before a command's first word
	 */
	public void list(@NotNull RootCommandNode<S> target, @NotNull CommandReach reach) {
		CommandTree.list(root, target, reach);
	}

	/**
	 * Tells whether a player may run a command they typed.
	 *
	 * @param typed the command, with or without its slash
	 * @param reach the reach of the player's groups before a command's first word
	 * @return whether their groups allow it
	 */
	public boolean allows(@NotNull String typed, @NotNull CommandReach reach) {
		return TypedCommand.of(parse(typed), reach).allowed();
	}

	/**
	 * Tells which of the server's suggestions for a command a player gets.
	 *
	 * @param typed the command so far, as the suggestions' ranges count it
	 * @param reach the reach of the player's groups before a command's first word
	 * @return whether a suggestion is shown
	 */
	public @NotNull Predicate<Suggestion> shown(@NotNull String typed, @NotNull CommandReach reach) {
		return ListedSuggestions.shown(parse(typed), reach);
	}

	/**
	 * Lists what the player's groups keep from them.
	 *
	 * @param reach the reach of the player's groups before a command's first word
	 * @return the commands without their slash, sorted
	 */
	public @NotNull List<String> hidden(@NotNull CommandReach reach) {
		return HiddenCommands.of(reader.getRoot(), sent -> true, reach);
	}

	// Nobody is given as the source: the server has told the client only what the player may use.
	private ParseResults<S> parse(String typed) {
		StringReader text = new StringReader(asRegistered(typed));
		if (text.canRead() && text.peek() == SLASH) text.skip();

		return reader.parse(text, null);
	}

	// Bukkit and Velocity run /CREW as /crew.
	private String asRegistered(String typed) {
		int start = typed.startsWith(String.valueOf(SLASH)) ? 1 : 0;
		int space = typed.indexOf(' ', start);
		int end = space < 0 ? typed.length() : space;
		String name = typed.substring(start, end);
		String registered = name.toLowerCase(Locale.ROOT);
		if (root.getChild(name) != null || root.getChild(registered) == null) return typed;

		return typed.substring(0, start) + registered + typed.substring(end);
	}
}
