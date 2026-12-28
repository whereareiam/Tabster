package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * The words Brigadier's nodes stand for.
 *
 * <p>A Bukkit plugin's command, and a simple one of Velocity, reads its words itself: to Brigadier all of them are one
 * argument. Their rules name the words nevertheless, so each word of that argument is read on its own.</p>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class NodeWords {
	// The name Bukkit gives the argument that holds everything behind a command, and the one Velocity gives it.
	private static final Set<String> OWN_WORDS = Set.of("args", "arguments");

	/**
	 * Returns the word of a node nobody typed yet.
	 *
	 * @param node   the node
	 * @param parent the node it lies below
	 */
	static @NotNull CommandWord untyped(@NotNull CommandNode<?> node, @NotNull CommandNode<?> parent) {
		if (!(node instanceof ArgumentCommandNode<?, ?>)) return CommandWord.of(node.getUsageText());

		return CommandWord.anyValue(node.getUsageText(), parent.getChildren().stream()
				.filter(LiteralCommandNode.class::isInstance)
				.map(CommandNode::getName)
				.collect(Collectors.toSet()));
	}

	/**
	 * Reads the words of a node someone typed.
	 *
	 * @param reach the reach of what is before it
	 * @param read  the node, as Brigadier read it
	 * @param typed the whole command
	 */
	static @NotNull CommandReach typed(@NotNull CommandReach reach, @NotNull ParsedCommandNode<?> read, @NotNull String typed) {
		return typed(reach, read.getNode(), read.getRange().get(typed));
	}

	/**
	 * Reads the words of a node with a text in its place.
	 *
	 * @param reach the reach of what is before it
	 * @param node  the node
	 * @param text  the text
	 */
	static @NotNull CommandReach typed(@NotNull CommandReach reach, @NotNull CommandNode<?> node, @NotNull String text) {
		String name = node.getUsageText();
		if (!(node instanceof ArgumentCommandNode<?, ?>)) return reach.then(CommandWord.of(name));
		if (!hasOwnWords(node)) return reach.then(CommandWord.argument(name, text));

		CommandReach read = reach;
		for (String word : text.strip().split("\\s+")) read = read.then(CommandWord.argument(name, word));

		return read;
	}

	/**
	 * Tells whether a node is the argument of a command that reads its words itself.
	 *
	 * @param node the node
	 */
	static boolean hasOwnWords(@NotNull CommandNode<?> node) {
		return node instanceof ArgumentCommandNode<?, ?> argument
				&& OWN_WORDS.contains(argument.getName())
				&& argument.getType() instanceof StringArgumentType text
				&& text.getType() == StringArgumentType.StringType.GREEDY_PHRASE;
	}
}
