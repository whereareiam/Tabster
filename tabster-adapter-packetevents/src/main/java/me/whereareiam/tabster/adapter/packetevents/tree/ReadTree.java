package me.whereareiam.tabster.adapter.packetevents.tree;

import com.github.retrooper.packetevents.protocol.chat.Node;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.packetevents.argument.PacketArguments;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Makes Brigadier's tree from the one a packet tells a client of. Nobody runs its commands.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReadTree {
	private static final Command<Void> RUNS = run -> Command.SINGLE_SUCCESS;

	private final List<Node> nodes;
	private final Map<Integer, CommandNode<Void>> made = new HashMap<>();

	/**
	 * Makes a tree.
	 *
	 * @param nodes the packet's nodes, which name each other by their place
	 * @param root  the place of the root
	 * @return the root
	 */
	public static @NotNull RootCommandNode<Void> of(@NotNull List<Node> nodes, int root) {
		ReadTree tree = new ReadTree(nodes);
		RootCommandNode<Void> made = new RootCommandNode<>();
		tree.made.put(root, made);
		tree.addChildren(nodes.get(root), made);

		return made;
	}

	private CommandNode<Void> make(int place) {
		CommandNode<Void> known = made.get(place);
		if (known != null) return known;

		Node node = nodes.get(place);
		CommandNode<Void> child = alone(node);
		// Kept before its children are made, which may lead back to it.
		made.put(place, child);
		addChildren(node, child);

		return child;
	}

	// Spigot sends its own commands below a second root, where /execute leads to.
	private CommandNode<Void> alone(Node node) {
		if ((node.getFlags() & Node.TYPE_MASK) == Node.TYPE_ROOT) return new RootCommandNode<>();

		ArgumentBuilder<Void, ?> builder = builder(node).requires(new PacketNode(node));
		if ((node.getFlags() & Node.FLAG_EXECUTABLE) != 0) builder.executes(RUNS);
		if ((node.getFlags() & Node.FLAG_REDIRECT) != 0) builder.redirect(make(node.getRedirectNodeIndex()));

		return builder.build();
	}

	private void addChildren(Node node, CommandNode<Void> parent) {
		for (int child : node.getChildren()) parent.addChild(make(child));
	}

	private static ArgumentBuilder<Void, ?> builder(Node node) {
		String name = node.getName().orElseThrow();

		return (node.getFlags() & Node.TYPE_MASK) == Node.TYPE_LITERAL
				? LiteralArgumentBuilder.literal(name)
				: RequiredArgumentBuilder.argument(name, PacketArguments.of(node));
	}
}
