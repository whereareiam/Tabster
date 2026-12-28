package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import me.whereareiam.tabster.common.reach.CommandRules;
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
	void anUnlistedCommandIsNotInTheTree() {
		RootCommandNode<Boolean> tree = CommandTree.listed(server, Trees.reach(
				CommandRules.builder().commands(Trees.rules("crew", "msg")).unlisted(Trees.rules("msg", "crew admin"))));

		assertEquals(List.of("crew"), names(tree));
		assertEquals(List.of("invite"), names(tree.getChild("crew")));
	}

	// Without the argument a client would not sign what is written in it.
	@Test
	void anUnlistedArgumentStaysWithoutItsSuggestions() {
		RootCommandNode<Boolean> tree = CommandTree.listed(server, Trees.reach(
				CommandRules.builder().commands(Trees.rules("mode")).unlisted(Trees.rules("mode <mode>"))));

		assertEquals(List.of(), suggested(tree));
		assertNotNull(tree.getChild("mode").getChild("mode").getCommand());
	}

	@Test
	void anArgumentWithAValueApartLeavesItsSuggestionsToTheServer() {
		assertEquals(List.of(), suggested(CommandTree.listed(server, Trees.reach(
				CommandRules.builder().commands(Trees.rules("*")).blocked(Trees.rules("mode creative"))))));
		assertEquals(List.of(), suggested(CommandTree.listed(server, Trees.listing("mode survival"))));
		assertEquals(List.of("creative", "survival"), suggested(CommandTree.listed(server, Trees.listing("mode"))));
	}

	@Test
	void nothingListedIsAnEmptyTree() {
		assertEquals(List.of(), names(CommandTree.listed(server, Trees.listing())));
	}

	// What a client completes /mode with by itself.
	private static List<String> suggested(RootCommandNode<Boolean> tree) {
		CommandDispatcher<Boolean> client = new CommandDispatcher<>(tree);

		return client.getCompletionSuggestions(client.parse("mode ", false)).join().getList().stream().map(Suggestion::getText).toList();
	}

	private static List<String> names(CommandNode<Boolean> node) {
		return node.getChildren().stream().map(CommandNode::getName).sorted().toList();
	}
}
