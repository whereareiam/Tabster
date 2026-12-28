package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.context.ParsedCommandNode;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

import java.util.stream.Collectors;

/**
 * The words Brigadier's nodes stand for.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class NodeWords {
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
	 * Returns the word of a node someone typed.
	 *
	 * @param read  the node, as Brigadier read it
	 * @param typed the whole command
	 */
	static @NotNull CommandWord typed(@NotNull ParsedCommandNode<?> read, @NotNull String typed) {
		return typed(read.getNode(), read.getRange().get(typed));
	}

	/**
	 * Returns the word of a node with a text in its place.
	 *
	 * @param node the node
	 * @param text the text
	 */
	static @NotNull CommandWord typed(@NotNull CommandNode<?> node, @NotNull String text) {
		String name = node.getUsageText();

		return node instanceof ArgumentCommandNode<?, ?> ? CommandWord.argument(name, text) : CommandWord.of(name);
	}
}
