package me.whereareiam.tabster.adapter.packetevents.tree;

import com.github.retrooper.packetevents.protocol.chat.Node;
import com.github.retrooper.packetevents.protocol.chat.Parsers;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes a tree that {@link ReadTree} made, or a copy of one, as a packet tells of it. The root comes first.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WrittenTree {
	/** The place of the root among the nodes. */
	public static final int ROOT = 0;
	private static final ResourceLocation ASK_SERVER = ResourceLocation.minecraft("ask_server");
	private static final int OWN_FLAGS = Node.FLAG_EXECUTABLE | Node.FLAG_REDIRECT | Node.FLAG_CUSTOM_SUGGESTIONS;

	private final Map<CommandNode<Void>, Integer> places = new IdentityHashMap<>();
	private final List<CommandNode<Void>> order = new ArrayList<>();

	/**
	 * Writes a tree.
	 *
	 * @param root its root
	 * @return the packet's nodes
	 */
	public static @NotNull List<Node> of(@NotNull RootCommandNode<Void> root) {
		WrittenTree tree = new WrittenTree();
		tree.place(root);
		// The list grows while it is gone through, until every node has its place.
		for (int next = 0; next < tree.order.size(); next++) {
			CommandNode<Void> node = tree.order.get(next);
			node.getChildren().forEach(tree::place);
			if (node.getRedirect() != null) tree.place(node.getRedirect());
		}

		return new ArrayList<>(tree.order.stream().map(tree::write).toList());
	}

	private void place(CommandNode<Void> node) {
		if (places.putIfAbsent(node, order.size()) == null) order.add(node);
	}

	private Node write(CommandNode<Void> node) {
		List<Integer> children = node.getChildren().stream().map(places::get).toList();
		if (node instanceof RootCommandNode<Void>) return new Node(Node.TYPE_ROOT, children, 0, null, (Parsers.Parser) null, null, null);

		Node sent = PacketNode.of(node);
		boolean asks = node instanceof ArgumentCommandNode<Void, ?> argument && argument.getCustomSuggestions() != null;
		ResourceLocation suggestions = asks ? ASK_SERVER : sent.getSuggestionsType().orElse(null);
		int redirect = node.getRedirect() == null ? 0 : places.get(node.getRedirect());

		return new Node(flags(node, sent, suggestions != null), children, redirect, sent.getName().orElse(null),
				sent.getParser().orElse(null), sent.getProperties().orElse(null), suggestions,
				asks ? null : sent.getSuggestionValues().orElse(null));
	}

	private static byte flags(CommandNode<Void> node, Node sent, boolean suggests) {
		int flags = sent.getFlags() & ~OWN_FLAGS;
		if (node.getCommand() != null) flags |= Node.FLAG_EXECUTABLE;
		if (node.getRedirect() != null) flags |= Node.FLAG_REDIRECT;
		if (suggests) flags |= Node.FLAG_CUSTOM_SUGGESTIONS;

		return (byte) flags;
	}
}
