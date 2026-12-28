package me.whereareiam.tabster.adapter.brigadier.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import me.whereareiam.tabster.adapter.brigadier.Trees;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.reach.CommandRules;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SentCommandsTest {
	private final CommandDispatcher<Boolean> server = Trees.server();
	private final SentCommands<Boolean> sent = sent();

	@Test
	void theWordsOfAPluginsCommandAreRuledOneByOne() {
		CommandReach reach = Trees.reach(CommandRules.builder()
				.commands(Trees.rules("island")).except(Trees.rules("island admin")).blocked(Trees.rules("island bank take")));

		assertTrue(sent.allows("/island", reach));
		assertTrue(sent.allows("/island home", reach));
		assertTrue(sent.allows("/island bank give 5", reach));
		assertFalse(sent.allows("/island admin reload", reach));
		assertFalse(sent.allows("/island  bank   take 5", reach));
		assertTrue(sent.allows("island bank give", Trees.listing("island bank give")));
		assertFalse(sent.allows("island bank", Trees.listing("island bank give")));
	}

	@Test
	void whatAPluginSuggestsIsJudgedByEveryWord() {
		CommandReach reach = Trees.reach(CommandRules.builder().commands(Trees.rules("island")).blocked(Trees.rules("island bank take")));

		assertEquals(List.of("bank", "home"), shown("/island ", 8, reach, "bank", "home"));
		assertEquals(List.of("give"), shown("/island bank ", 13, reach, "give", "take"));
		assertEquals(List.of("bank"), shown("/island ", 8, Trees.listing("island bank give"), "bank", "home"));
	}

	@Test
	void aCommandIsReadWithoutAskingWhoTypedIt() {
		CommandReach reach = Trees.reach(CommandRules.builder().commands(Trees.rules("*")).blocked(Trees.rules("slay <targets>")));

		assertFalse(sent.allows("/slay @e", reach));
		assertTrue(sent.allows("/slay @e", Trees.listing("slay")));
	}

	@Test
	void capitalsDoNotGetPastARule() {
		CommandReach reach = Trees.reach(CommandRules.builder().commands(Trees.rules("*")).blocked(Trees.rules("slay <targets>")));

		assertFalse(sent.allows("/SLAY @e", reach));
		assertFalse(sent.allows("/Mode creative", Trees.reach(CommandRules.builder()
				.commands(Trees.rules("*")).blocked(Trees.rules("mode creative")))));
	}

	@Test
	void whatTheServerDidNotTellIsReadWordByWord() {
		CommandReach reach = Trees.reach(CommandRules.builder().commands(Trees.rules("*")).blocked(Trees.rules("crew ban")));

		assertFalse(sent.allows("/crew ban Alice", reach));
		assertFalse(sent.allows("/unheard", Trees.listing("crew")));
		assertFalse(sent.allows("/", Trees.listing("crew")));
	}

	@Test
	void theServersOwnRootIsFilledAgain() {
		RootCommandNode<Boolean> root = server.getRoot();
		root.getChildren().clear();
		sent.list(root, Trees.listing("execute", "island bank", "slay"));

		assertEquals(List.of("execute", "island", "slay"), root.getChildren().stream().map(CommandNode::getName).sorted().toList());
		assertSame(root, child(root, "execute", "run").getRedirect());
		assertTrue(((ArgumentCommandNode<?, ?>) child(root, "slay", "targets")).getType() instanceof Selector);
		assertNull(child(root, "island").getCommand());
		assertNotNull(((ArgumentCommandNode<?, ?>) child(root, "island", "args")).getCustomSuggestions());
	}

	@Test
	void hiddenCommandsAreFoundWithoutASource() {
		assertEquals(List.of("execute", "island", "mode", "msg", "slay", "stop", "tell"), sent.hidden(Trees.listing("crew")));
	}

	private SentCommands<Boolean> sent() {
		server.register(LiteralArgumentBuilder.<Boolean>literal("island").executes(run -> 1)
				.then(RequiredArgumentBuilder.<Boolean, String>argument("args", StringArgumentType.greedyString()).executes(run -> 1)));
		server.register(LiteralArgumentBuilder.<Boolean>literal("slay")
				.then(RequiredArgumentBuilder.<Boolean, String>argument("targets", new Selector()).executes(run -> 1)));

		return new SentCommands<>(server.getRoot());
	}

	private List<String> shown(String typed, int from, CommandReach reach, String... suggested) {
		return Stream.of(suggested)
				.filter(text -> sent.shown(typed, reach).test(new Suggestion(StringRange.between(from, typed.length()), text)))
				.toList();
	}

	private static CommandNode<Boolean> child(CommandNode<Boolean> node, String... names) {
		CommandNode<Boolean> child = node;
		for (String name : names) child = child.getChild(name);

		return child;
	}

	/** Reads as the game's selectors do: nobody without a source may use one. */
	private static final class Selector implements ArgumentType<String> {
		@Override
		public String parse(StringReader reader) {
			return reader.readUnquotedString().isEmpty() ? String.valueOf(reader.read()) + reader.readUnquotedString() : "";
		}

		@Override
		public <S> String parse(StringReader reader, S source) throws CommandSyntaxException {
			throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().create();
		}
	}
}
