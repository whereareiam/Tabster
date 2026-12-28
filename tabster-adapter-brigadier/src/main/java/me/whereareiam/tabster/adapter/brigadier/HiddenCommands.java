package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Finds what the server would let someone use and their groups do not allow.
 *
 * @param <S> who runs the tree's commands
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class HiddenCommands<S> {
	private final S source;
	private final Set<String> found = new TreeSet<>();

	/**
	 * Lists the hidden commands. One that is hidden stands for everything below it; one that is listed in part is named by
	 * the subcommands that are not. A single value of an argument is not named, since a command does not know its values.
	 *
	 * @param root   the tree's root
	 * @param source who might run them
	 * @param start  the reach of their groups before a command's first word
	 * @param <S>    who runs the tree's commands
	 * @return the commands without their slash, sorted
	 */
	public static <S> @NotNull List<String> of(@NotNull RootCommandNode<S> root, @NotNull S source, @NotNull CommandReach start) {
		HiddenCommands<S> hidden = new HiddenCommands<>(source);
		hidden.search(root, "", start);

		return List.copyOf(hidden.found);
	}

	private void search(CommandNode<S> node, String path, CommandReach reach) {
		for (CommandNode<S> child : node.getChildren()) {
			if (!child.canUse(source)) continue;

			String command = path + child.getUsageText();
			CommandReach below = reach.then(NodeWords.untyped(child, node));
			if (!below.leadsOn()) {
				found.add(command);
				continue;
			}

			if (!below.allowsAll()) search(child, command + " ", below);
		}
	}
}
