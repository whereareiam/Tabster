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

/**
 * Copies a tree of commands with only what a player's groups show, for the client that completes commands from it. The
 * tree that is copied stays as it is.
 *
 * <p>A node other nodes lead to is copied once for each way of going on from it: {@code /tell} leads to {@code /msg}, and
 * a player who has only {@code /tell} gets what is below {@code /msg} without {@code /msg} itself.</p>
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
	private final RootCommandNode<S> root = new RootCommandNode<>();
	private final Map<CommandNode<S>, Map<Way, CommandNode<S>>> copies = new IdentityHashMap<>();

	/**
	 * Copies a tree.
	 *
	 * @param root  the tree's root
	 * @param start the reach of the player's groups before a command's first word
	 * @param <S>   who runs the tree's commands
	 * @return the root of the copy
	 */
	public static <S> @NotNull RootCommandNode<S> listed(@NotNull RootCommandNode<S> root, @NotNull CommandReach start) {
		CommandTree<S> tree = new CommandTree<>(start);
		tree.copyChildren(root, tree.root, start);

		return tree.root;
	}

	private void copyChildren(CommandNode<S> node, CommandNode<S> copy, CommandReach reach) {
		for (CommandNode<S> child : node.getChildren()) {
			CommandWord word = NodeWords.untyped(child, node);
			CommandReach below = reach.then(word);
			boolean argument = child instanceof ArgumentCommandNode<?, ?>;
			boolean unlisted = argument && below.leadsOn() && !below.shows();
			if (!below.shows() && !unlisted) continue;

			copy.addChild(copy(child, new Way(below, unlisted || argument && reach.dependsOnValue(word))));
		}
	}

	private CommandNode<S> copy(CommandNode<S> node, Way way) {
		// A command that holds another starts over with it.
		if (node instanceof RootCommandNode<S>) return root;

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

	private static <S> ArgumentBuilder<S, ?> builder(CommandNode<S> node, boolean asks) {
		if (asks && node instanceof ArgumentCommandNode<S, ?> argument)
			return argument.createBuilder().suggests((context, suggestions) -> Suggestions.empty());

		return node.createBuilder();
	}

	/**
	 * How a node is copied: what is listed from it on, and whether its values are the server's to suggest.
	 */
	private record Way(CommandReach reach, boolean asks) {
	}
}
