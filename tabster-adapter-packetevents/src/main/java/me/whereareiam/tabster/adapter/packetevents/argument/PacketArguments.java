package me.whereareiam.tabster.adapter.packetevents.argument;

import com.github.retrooper.packetevents.protocol.chat.Node;
import com.github.retrooper.packetevents.protocol.chat.Parsers;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads the arguments a client is told of. A packet names the type of each, and what can be told without the game is where
 * its text ends, which is all a group's rule asks.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PacketArguments {
	private static final ArgumentType<?> TEXT = new TextArgument();
	private static final Map<Parsers.Parser, ArgumentType<?>> TYPES = types();
	// How brigadier:string says which words it takes.
	private static final List<StringArgumentType> STRINGS =
			List.of(StringArgumentType.word(), StringArgumentType.string(), StringArgumentType.greedyString());

	/**
	 * Returns what reads an argument.
	 *
	 * @param node the argument, as a packet tells of it
	 * @return its type
	 */
	public static @NotNull ArgumentType<?> of(@NotNull Node node) {
		Parsers.Parser parser = node.getParser().orElse(null);
		if (parser == null) return TEXT;
		if (parser != Parsers.BRIGADIER_STRING) return TYPES.getOrDefault(parser, TEXT);

		return node.getProperties()
				.filter(properties -> !properties.isEmpty() && properties.getFirst() instanceof Integer)
				.map(properties -> (Integer) properties.getFirst())
				.filter(kind -> kind >= 0 && kind < STRINGS.size())
				.<ArgumentType<?>>map(STRINGS::get)
				.orElse(TEXT);
	}

	private static Map<Parsers.Parser, ArgumentType<?>> types() {
		Map<Parsers.Parser, ArgumentType<?>> types = new HashMap<>();
		add(types, BoolArgumentType.bool(), Parsers.BRIGADIER_BOOL, Parsers.BOOL);
		add(types, FloatArgumentType.floatArg(), Parsers.BRIGADIER_FLOAT, Parsers.FLOAT);
		add(types, DoubleArgumentType.doubleArg(), Parsers.BRIGADIER_DOUBLE, Parsers.DOUBLE);
		add(types, IntegerArgumentType.integer(), Parsers.BRIGADIER_INTEGER, Parsers.INTEGER);
		add(types, LongArgumentType.longArg(), Parsers.BRIGADIER_LONG, Parsers.LONG);

		add(types, StringArgumentType.word(), Parsers.WORD);
		add(types, StringArgumentType.string(), Parsers.QUOTED_STRING);
		add(types, StringArgumentType.greedyString(), Parsers.GREEDY_STRING, Parsers.MESSAGE);

		add(types, new PositionArgument(2), Parsers.VEC2, Parsers.COLUMN_POS, Parsers.ROTATION);
		add(types, new PositionArgument(3), Parsers.VEC3, Parsers.BLOCK_POS);

		return Map.copyOf(types);
	}

	private static void add(Map<Parsers.Parser, ArgumentType<?>> types, ArgumentType<?> type, Parsers.Parser... parsers) {
		for (Parsers.Parser parser : parsers) types.put(parser, type);
	}
}
