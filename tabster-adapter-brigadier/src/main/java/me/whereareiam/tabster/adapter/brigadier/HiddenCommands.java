package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

/**
 * Finds what the server would let someone use and their groups do not allow.
 *
 * @param <S> who runs the tree's commands
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class HiddenCommands<S> {
	private final Predicate<CommandNode<S>> usable;
	private final Set<String> found = new TreeSet<>();

	/**
	 * Lists the hidden commands. One that is hidden stands for everything below it; one that is listed in part is named by
	 * the subcommands that are not. A single value of an argument is not named, since a command does not know its values, and
	 * neither is the second name a server gives a command, {@code minecraft:kill} beside {@code kill}.
	 *
	 * @param root   the tree's root
	 * @param usable whether the server lets them use a node
	 * @param start  the reach of their groups before a command's first word
	 * @param <S>    who runs the tree's commands
	 * @return the commands without their slash, sorted
	 */
	public static <S> @NotNull List<String> of(@NotNull RootCommandNode<S> root, @NotNull Predicate<CommandNode<S>> usable,
			@NotNull CommandReach start) {
		HiddenCommands<S> hidden = new HiddenCommands<>(usable);
		hidden.search(root, "", start);

		return List.copyOf(hidden.found);
	}

	private void search(CommandNode<S> node, String path, CommandReach reach) {
		for (CommandNode<S> child : node.getChildren()) {
			if (!usable.test(child) || isSecondName(child, node)) continue;

			String command = path + child.getUsageText();
			CommandReach below = reach.then(NodeWords.untyped(child, node));
			if (!below.leadsOn()) {
				found.add(command);
				continue;
			}

			if (!below.allowsAll()) search(child, command + " ", below);
		}
	}

	private static boolean isSecondName(CommandNode<?> child, CommandNode<?> node) {
		return CommandWord.of(child.getName()).withoutNamespace().map(CommandWord::text).map(node::getChild).isPresent();
	}
}
