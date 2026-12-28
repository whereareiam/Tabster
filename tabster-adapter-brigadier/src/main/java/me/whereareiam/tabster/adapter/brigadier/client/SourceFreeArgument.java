package me.whereareiam.tabster.adapter.brigadier.client;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Reads an argument as its own type does, without asking who typed it. The game lets only some players use a selector, and
 * without a source it would let nobody, so that a rule about the argument would no longer be seen to fit.
 *
 * @param <T> what the argument is read as
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class SourceFreeArgument<T> implements ArgumentType<T> {
	private final ArgumentType<T> type;

	@Override
	public T parse(StringReader reader) throws CommandSyntaxException {
		return type.parse(reader);
	}

	/**
	 * Begins the copy of a node that is read for anyone.
	 *
	 * @param node the node
	 * @param <S>  who runs the tree's commands
	 * @return the copy's builder
	 */
	static <S> @NotNull ArgumentBuilder<S, ?> builder(@NotNull CommandNode<S> node) {
		ArgumentBuilder<S, ?> builder = node instanceof ArgumentCommandNode<S, ?> argument ? free(argument) : node.createBuilder();

		return builder.requires(anyone -> true);
	}

	private static <S, T> ArgumentBuilder<S, ?> free(ArgumentCommandNode<S, T> node) {
		if (node.getType() instanceof StringArgumentType) return node.createBuilder();

		return RequiredArgumentBuilder.<S, T>argument(node.getName(), new SourceFreeArgument<>(node.getType())).executes(node.getCommand());
	}
}
