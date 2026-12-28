package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class CommandTreeTest {
	private final RootCommandNode<Boolean> server = Trees.server().getRoot();

	@Test
	void onlyListedCommandsAreCopied() {
		RootCommandNode<Boolean> tree = CommandTree.listed(server, Trees.listing("msg", "crew invite"));

		assertEquals(List.of("crew", "msg"), names(tree));
		assertEquals(List.of("invite"), names(tree.getChild("crew")));
		assertNotNull(tree.getChild("crew").getChild("invite").getChild("player").getCommand());
	}

	@Test
	void aCommandListedInPartCannotBeRunAlone() {
		assertNotNull(server.getChild("crew").getCommand());
		assertNull(CommandTree.listed(server, Trees.listing("crew invite")).getChild("crew").getCommand());
		assertNotNull(CommandTree.listed(server, Trees.listing("crew")).getChild("crew").getCommand());
	}

	@Test
	void anAliasKeepsWhatItLeadsToWithoutShowingIt() {
		RootCommandNode<Boolean> tree = CommandTree.listed(server, Trees.listing("tell"));

		assertEquals(List.of("tell"), names(tree));
		assertEquals(List.of("text"), names(tree.getChild("tell").getRedirect()));
	}

	@Test
	void aCommandThatLeadsBackToItselfIsCopiedOnce() {
		RootCommandNode<Boolean> tree = CommandTree.listed(server, Trees.listing("execute", "crew"));
		CommandNode<Boolean> execute = tree.getChild("execute");

		assertSame(execute, execute.getChild("as").getChild("count").getRedirect());
		assertSame(tree, execute.getChild("run").getRedirect());
	}

	@Test
	void nothingListedIsAnEmptyTree() {
		assertEquals(List.of(), names(CommandTree.listed(server, Trees.listing())));
	}

	private static List<String> names(CommandNode<Boolean> node) {
		return node.getChildren().stream().map(CommandNode::getName).sorted().toList();
	}
}
