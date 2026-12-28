package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.reach.CommandRule;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.common.reach.DefaultCommandReach;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Stream;

/**
 * The commands the tests filter, shaped as the game's: subcommands and arguments, an alias that leads to another command,
 * a command that holds others, and one only an operator may use. Their source is whether they are an operator.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Trees {
	public static @NotNull CommandDispatcher<Boolean> server() {
		CommandDispatcher<Boolean> server = new CommandDispatcher<>();
		server.register(word("crew").executes(run -> 1)
				.then(word("invite").then(value("player", StringArgumentType.word()).executes(run -> 1)))
				.then(word("admin").then(word("reload").executes(run -> 1))));

		LiteralCommandNode<Boolean> msg = server.register(word("msg")
				.then(value("text", StringArgumentType.greedyString()).executes(run -> 1)));
		server.register(word("tell").redirect(msg));

		LiteralCommandNode<Boolean> execute = server.register(word("execute"));
		server.register(word("execute")
				.then(word("as").then(value("count", IntegerArgumentType.integer()).redirect(execute)))
				.then(word("run").redirect(server.getRoot())));

		server.register(word("mode").then(value("mode", StringArgumentType.word())
				.suggests((context, modes) -> modes.suggest("creative").suggest("survival").buildFuture())
				.executes(run -> 1)));

		server.register(word("stop").requires(operator -> operator).executes(run -> 1));

		return server;
	}

	public static @NotNull CommandReach listing(@NotNull String... commands) {
		return reach(CommandRules.builder().commands(rules(commands)));
	}

	public static @NotNull CommandReach reach(@NotNull CommandRules.CommandRulesBuilder rules) {
		return DefaultCommandReach.into(List.of(rules.build()));
	}

	public static @NotNull List<CommandRule> rules(@NotNull String... commands) {
		return Stream.of(commands).map(CommandRule::of).toList();
	}

	private static LiteralArgumentBuilder<Boolean> word(String word) {
		return LiteralArgumentBuilder.literal(word);
	}

	private static <T> RequiredArgumentBuilder<Boolean, T> value(String name, ArgumentType<T> type) {
		return RequiredArgumentBuilder.argument(name, type);
	}
}
