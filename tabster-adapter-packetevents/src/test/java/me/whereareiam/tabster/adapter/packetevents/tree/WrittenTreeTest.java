package me.whereareiam.tabster.adapter.packetevents.tree;

import com.github.retrooper.packetevents.protocol.chat.Node;
import com.github.retrooper.packetevents.protocol.chat.Parsers;
import com.github.retrooper.packetevents.resources.ResourceLocation;
import com.mojang.brigadier.tree.RootCommandNode;
import me.whereareiam.tabster.adapter.brigadier.client.SentCommands;
import me.whereareiam.tabster.adapter.packetevents.WithoutServer;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.reach.CommandRule;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.common.reach.DefaultCommandReach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WrittenTreeTest {
	@BeforeAll
	static void loadPacketEvents() {
		WithoutServer.install();
	}

	private static final int LITERAL = Node.TYPE_LITERAL;
	private static final int ARGUMENT = Node.TYPE_ARGUMENT;

	// execute as <targets> → execute, execute run → root, gamemode <mode>, and stop, which only some may use.
	private final List<Node> packet = List.of(
			node(Node.TYPE_ROOT, null, null, 0, 1, 5, 7),
			node(LITERAL, "execute", null, 0, 2, 4),
			node(LITERAL, "as", null, 0, 3),
			node(ARGUMENT | Node.FLAG_REDIRECT, "targets", Parsers.ENTITY, 1),
			node(LITERAL | Node.FLAG_REDIRECT, "run", null, 0),
			node(LITERAL, "gamemode", null, 0, 6),
			node(ARGUMENT | Node.FLAG_EXECUTABLE, "mode", Parsers.GAMEMODE, 0),
			node(LITERAL | Node.FLAG_EXECUTABLE | Node.FLAG_RESTRICTED, "stop", null, 0)
	);
	private final SentCommands<Void> sent = new SentCommands<>(ReadTree.of(packet, 0));

	@Test
	void aTreeWithEverythingIsWrittenAsItWas() {
		List<Node> written = listed(CommandReach.unlimited());

		assertEquals(packet.size(), written.size());
		assertEquals(List.of("execute", "gamemode", "stop"), names(written, written.getFirst()));

		Node targets = named(written, "targets");
		assertEquals("execute", written.get(targets.getRedirectNodeIndex()).getName().orElseThrow());
		assertEquals(Optional.of(Parsers.ENTITY), targets.getParser());
		assertEquals(Node.TYPE_ARGUMENT | Node.FLAG_REDIRECT, targets.getFlags());

		assertEquals(WrittenTree.ROOT, named(written, "run").getRedirectNodeIndex());
		assertEquals(Node.TYPE_LITERAL | Node.FLAG_EXECUTABLE | Node.FLAG_RESTRICTED, named(written, "stop").getFlags());
	}

	@Test
	void whatIsNotListedIsNotWritten() {
		List<Node> written = listed(reach(CommandRules.builder().commands(rules("gamemode"))));

		assertEquals(List.of("gamemode"), names(written, written.getFirst()));
		assertEquals(3, written.size());
	}

	@Test
	void aValueListedApartIsAskedOfTheServer() {
		Node mode = named(listed(reach(CommandRules.builder().commands(rules("*")).blocked(rules("gamemode creative")))), "mode");

		assertEquals(Optional.of(ResourceLocation.minecraft("ask_server")), mode.getSuggestionsType());
		assertTrue((mode.getFlags() & Node.FLAG_CUSTOM_SUGGESTIONS) != 0);
	}

	@Test
	void aCommandIsReadByThePacketsArguments() {
		CommandReach reach = reach(CommandRules.builder().commands(rules("*")).blocked(rules("gamemode creative", "stop")));

		assertFalse(sent.allows("/execute as @e[name=\"a b\"] run gamemode creative", reach));
		assertTrue(sent.allows("/execute as @e[name=\"a b\"] run gamemode survival", reach));
		assertFalse(sent.allows("/execute as Steve as Alex run stop", reach));
	}

	@Test
	void aSecondRootIsFilteredAsTheFirst() {
		SentCommands<Void> spigot = new SentCommands<>(ReadTree.of(List.of(
				node(Node.TYPE_ROOT, null, null, 0, 1, 3),
				node(LITERAL, "execute", null, 0, 2),
				node(LITERAL | Node.FLAG_REDIRECT, "run", null, 4),
				node(LITERAL | Node.FLAG_EXECUTABLE, "plugins", null, 0),
				node(Node.TYPE_ROOT, null, null, 0, 5, 1),
				node(LITERAL | Node.FLAG_EXECUTABLE, "stop", null, 0)
		), 0));
		CommandReach reach = reach(CommandRules.builder().commands(rules("*")).blocked(rules("stop")));

		RootCommandNode<Void> root = new RootCommandNode<>();
		spigot.list(root, reach);
		List<Node> written = WrittenTree.of(root);

		Node second = written.get(named(written, "run").getRedirectNodeIndex());
		assertEquals(List.of("execute", "plugins"), names(written, written.getFirst()));
		assertEquals(List.of("execute"), names(written, second));
		assertFalse(spigot.allows("/execute run stop", reach));
		assertTrue(spigot.allows("/execute run execute run plugins", reach));
	}

	private List<Node> listed(CommandReach reach) {
		RootCommandNode<Void> root = new RootCommandNode<>();
		sent.list(root, reach);

		return WrittenTree.of(root);
	}

	private static CommandReach reach(CommandRules.CommandRulesBuilder rules) {
		return DefaultCommandReach.into(List.of(rules.build()));
	}

	private static List<CommandRule> rules(String... commands) {
		return Stream.of(commands).map(CommandRule::of).toList();
	}

	private static List<String> names(List<Node> nodes, Node parent) {
		return parent.getChildren().stream().map(child -> nodes.get(child).getName().orElseThrow()).toList();
	}

	private static Node named(List<Node> nodes, String name) {
		return nodes.stream().filter(node -> node.getName().equals(Optional.of(name))).findFirst().orElseThrow();
	}

	private static Node node(int flags, String name, Parsers.Parser parser, int redirect, Integer... children) {
		return new Node((byte) flags, List.of(children), redirect, name, parser, null, null);
	}
}
