package me.whereareiam.tabster.adapter.packetevents.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.jetbrains.annotations.NotNull;

/**
 * Reads an argument of the game as far as the next space that is not inside its brackets or quotes: {@code Steve},
 * {@code @e[name="a b"]}, {@code stone{Damage: 1}}. What it means is the server's to find out.
 */
final class TextArgument implements ArgumentType<String> {
	private static final char ESCAPE = '\\';

	@Override
	public String parse(@NotNull StringReader reader) throws CommandSyntaxException {
		int start = reader.getCursor();
		int depth = 0;
		while (reader.canRead() && (depth > 0 || reader.peek() != ' ')) {
			char next = reader.read();
			if (StringReader.isQuotedStringStart(next) && (depth > 0 || reader.getCursor() == start + 1)) skipQuoted(reader, next);
			else depth = Math.max(0, depth + step(next));
		}
		if (reader.getCursor() == start)
			throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(reader);

		return reader.getString().substring(start, reader.getCursor());
	}

	private static int step(char next) {
		return switch (next) {
			case '[', '{', '(' -> 1;
			case ']', '}', ')' -> -1;
			default -> 0;
		};
	}

	private static void skipQuoted(StringReader reader, char quote) {
		while (reader.canRead()) {
			char next = reader.read();
			if (next == quote) return;
			if (next == ESCAPE && reader.canRead()) reader.skip();
		}
	}
}
