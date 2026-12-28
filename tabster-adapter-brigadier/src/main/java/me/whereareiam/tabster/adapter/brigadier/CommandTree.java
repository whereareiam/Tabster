package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Copies a tree of commands with only what a player's groups show, for the client that completes commands from it. The
 * tree that is copied stays as it is.
 *
 * <p>A node other nodes lead to is copied once for each way of going on from it: {@code /tell} leads to {@code /msg}, and
 * a player who has only {@code /tell} gets what is below {@code /msg} without {@code /msg} itself.</p>
 *
 * <p>A command that holds another, such as {@code /execute … run}, leads to the root of the tree, or to a root of its own
 * below which a server keeps some of its commands. What follows it starts over there.</p>
 *
 * <p>An argument some values of which are not to be suggested gets suggestions of its own in the copy, which a client does
 * not know and therefore asks the server for; {@link ListedSuggestions} then answers. It stays in the tree even when none
 * of its values are suggested, since a client signs a chat message only as an argument it was told of.</p>
 *
 * @param <S> who runs the tree's commands
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class CommandTree<S> {
	private final CommandReach start;
	// Begins the copy of a node with what is the node's own.
	private final Function<CommandNode<S>, ArgumentBuilder<S, ?>> builders;
	private final Map<CommandNode<S>, Map<Way, CommandNode<S>>> copies = new IdentityHashMap<>();
	private final Map<CommandNode<S>, RootCommandNode<S>> roots = new IdentityHashMap<>();

	/**
	 * Copies a tree.
	 *
	 * @param root  the tree's root
	 * @param start the reach of the player's groups before a command's first word
	 * @param <S>   who runs the tree's commands
	 * @return the root of the copy
	 */
	public static <S> @NotNull RootCommandNode<S> listed(@NotNull RootCommandNode<S> root, @NotNull CommandReach start) {
		RootCommandNode<S> copy = new RootCommandNode<>();
		list(root, copy, start);

		return copy;
	}

	/**
	 * Copies a tree below another root.
	 *
	 * @param root   the tree's root
	 * @param target the root of the copy, without children
	 * @param start  the reach of the player's groups before a command's first word
	 * @param <S>    who runs the tree's commands
	 */
	public static <S> void list(@NotNull RootCommandNode<S> root, @NotNull RootCommandNode<S> target, @NotNull CommandReach start) {
		new CommandTree<S>(start, CommandNode::createBuilder).copyRoot(root, target);
	}

	/**
	 * Copies a whole tree with nodes of another making.
	 *
	 * @param root     the tree's root
	 * @param builders begins the copy of a node, without what lies below it or where it leads
	 * @param <S>      who runs the tree's commands
	 * @return the root of the copy
	 */
	public static <S> @NotNull RootCommandNode<S> copied(@NotNull RootCommandNode<S> root,
			@NotNull Function<CommandNode<S>, ArgumentBuilder<S, ?>> builders) {
		RootCommandNode<S> copy = new RootCommandNode<>();
		new CommandTree<>(CommandReach.unlimited(), builders).copyRoot(root, copy);

		return copy;
	}

	private RootCommandNode<S> copyRoot(CommandNode<S> root, RootCommandNode<S> copy) {
		// Kept before its commands are copied, which may lead back to it.
		roots.put(root, copy);
		copyChildren(root, copy, start);

		return copy;
	}

	private void copyChildren(CommandNode<S> node, CommandNode<S> copy, CommandReach reach) {
		for (CommandNode<S> child : node.getChildren()) {
			CommandWord word = NodeWords.untyped(child, node);
			CommandReach below = reach.then(word);
			boolean argument = child instanceof ArgumentCommandNode<?, ?>;
			boolean unlisted = argument && below.leadsOn() && !below.shows();
			if (!below.shows() && !unlisted) continue;

			copy.addChild(copy(child, new Way(below, unlisted || asks(child, word, reach, below))));
		}
	}

	private static boolean asks(CommandNode<?> node, CommandWord word, CommandReach reach, CommandReach below) {
		if (!(node instanceof ArgumentCommandNode<?, ?>)) return false;

		return reach.dependsOnValue(word) || NodeWords.hasOwnWords(node) && !below.allowsAll();
	}

	private CommandNode<S> copy(CommandNode<S> node, Way way) {
		if (node instanceof RootCommandNode<S>) {
			RootCommandNode<S> known = roots.get(node);
			return known != null ? known : copyRoot(node, new RootCommandNode<>());
		}

		Map<Way, CommandNode<S>> known = copies.computeIfAbsent(node, ignored -> new HashMap<>());
		CommandNode<S> copied = known.get(way);
		if (copied != null) return copied;

		CommandNode<S> copy = alone(node, way);
		// Kept before its children are copied, which may lead back to it.
		known.put(way, copy);
		if (copy.getRedirect() == null) copyChildren(node, copy, way.reach());

		return copy;
	}

	// The node without its children, running and leading somewhere else only as far as it is listed itself.
	private CommandNode<S> alone(CommandNode<S> node, Way way) {
		ArgumentBuilder<S, ?> builder = builder(node, way.asks());
		CommandNode<S> target = node.getRedirect();
		boolean allowed = way.reach().allows();
		boolean leads = target != null && (allowed || !(target instanceof RootCommandNode<S>));

		if (!allowed) builder.executes(null);
		builder.forward(leads ? copy(target, new Way(way.reach(), false)) : null, node.getRedirectModifier(), node.isFork());

		return builder.build();
	}

	private ArgumentBuilder<S, ?> builder(CommandNode<S> node, boolean asks) {
		if (asks && node instanceof ArgumentCommandNode<S, ?> argument)
			return argument.createBuilder().suggests((context, suggestions) -> Suggestions.empty());

		return builders.apply(node);
	}

	/**
	 * How a node is copied: what is listed from it on, and whether its values are the server's to suggest.
	 */
	private record Way(CommandReach reach, boolean asks) {
	}
}
