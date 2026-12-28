package me.whereareiam.tabster.adapter.packetevents.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Reads the numbers of a place or a direction, {@code ~ 64 ^-1.5}, with a space between them.
 */
@RequiredArgsConstructor
final class PositionArgument implements ArgumentType<String> {
	private static final String STARTS = "~^+-.0123456789";

	private final int numbers;

	@Override
	public String parse(@NotNull StringReader reader) throws CommandSyntaxException {
		int start = reader.getCursor();
		for (int number = 0; number < numbers; number++) {
			if (number > 0) reader.expect(' ');
			if (!reader.canRead() || STARTS.indexOf(reader.peek()) < 0)
				throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerExpectedDouble().createWithContext(reader);

			while (reader.canRead() && reader.peek() != ' ') reader.skip();
		}

		return reader.getString().substring(start, reader.getCursor());
	}
}
