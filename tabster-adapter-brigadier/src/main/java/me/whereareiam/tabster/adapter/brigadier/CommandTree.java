package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Copies a tree of commands with only what a player's groups list, for the client that completes commands from it. The
 * tree that is copied stays as it is.
 *
 * <p>A node other nodes lead to is copied once for each way of going on from it: {@code /tell} leads to {@code /msg}, and
 * a player who has only {@code /tell} gets what is below {@code /msg} without {@code /msg} itself.</p>
 *
 * @param <S> who runs the tree's commands
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class CommandTree<S> {
	private final CommandReach start;
	private final RootCommandNode<S> root = new RootCommandNode<>();
	private final Map<CommandNode<S>, Map<CommandReach, CommandNode<S>>> copies = new IdentityHashMap<>();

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
			CommandReach below = reach.then(child.getUsageText());
			if (below.leadsOn()) copy.addChild(copy(child, below));
		}
	}

	private CommandNode<S> copy(CommandNode<S> node, CommandReach reach) {
		// A command that holds another starts over with it.
		if (node instanceof RootCommandNode<S>) return root;

		Map<CommandReach, CommandNode<S>> known = copies.computeIfAbsent(node, ignored -> new HashMap<>());
		CommandNode<S> copied = known.get(reach);
		if (copied != null) return copied;

		CommandNode<S> copy = alone(node, reach);
		// Kept before its children are copied, which may lead back to it.
		known.put(reach, copy);
		if (copy.getRedirect() == null) copyChildren(node, copy, reach);

		return copy;
	}

	// The node without its children, running and leading somewhere else only as far as it is listed itself.
	private CommandNode<S> alone(CommandNode<S> node, CommandReach reach) {
		ArgumentBuilder<S, ?> builder = node.createBuilder();
		CommandNode<S> target = node.getRedirect();
		boolean leads = target != null && (reach.allows() || !(target instanceof RootCommandNode<S>));

		if (!reach.allows()) builder.executes(null);
		builder.forward(leads ? copy(target, reach) : null, node.getRedirectModifier(), node.isFork());

		return builder.build();
	}
}
