package me.whereareiam.tabster.adapter.packetevents.argument;

import com.github.retrooper.packetevents.protocol.chat.Node;
import com.github.retrooper.packetevents.protocol.chat.Parsers;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.whereareiam.tabster.adapter.packetevents.WithoutServer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PacketArgumentsTest {
	@BeforeAll
	static void loadPacketEvents() {
		WithoutServer.install();
	}

	@Test
	void anArgumentEndsAtTheSpaceBehindIt() throws CommandSyntaxException {
		assertEquals(" rest", behind(Parsers.ENTITY, "Steve rest"));
		assertEquals(" rest", behind(Parsers.ENTITY, "@e[name=\"a ] b\", limit = 1] rest"));
		assertEquals(" rest", behind(Parsers.ITEM_STACK, "stone[custom_name='it\\'s [mine'] rest"));
		assertEquals(" rest", behind(Parsers.COMPONENT, "\"some text\" rest"));
		assertEquals(" rest", behind(Parsers.SCORE_HOLDER, "don't rest"));
		assertEquals("", behind(Parsers.MESSAGE, "all of it"));
		assertEquals("", behind(Parsers.NBT, "{never: closed"));
	}

	@Test
	void aPlaceHasSeveralNumbers() throws CommandSyntaxException {
		assertEquals(" rest", behind(Parsers.VEC3, "~ 64 ^-1.5 rest"));
		assertEquals(" rest", behind(Parsers.COLUMN_POS, "1 2 rest"));
		assertThrows(CommandSyntaxException.class, () -> behind(Parsers.VEC3, "Steve 1 2"));
		assertThrows(CommandSyntaxException.class, () -> behind(Parsers.VEC3, "1 2"));
	}

	@Test
	void aTextTakesTheWordsItsKindTakes() throws CommandSyntaxException {
		assertEquals(" two three", behind(Parsers.BRIGADIER_STRING, "one two three", 0));
		assertEquals(" three", behind(Parsers.BRIGADIER_STRING, "\"one two\" three", 1));
		assertEquals("", behind(Parsers.BRIGADIER_STRING, "one two three", 2));
	}

	private static String behind(Parsers.Parser parser, String text, Object... properties) throws CommandSyntaxException {
		StringReader reader = new StringReader(text);
		PacketArguments.of(new Node(Node.TYPE_ARGUMENT, List.of(), 0, "value", parser, List.of(properties), null)).parse(reader);

		return reader.getRemaining();
	}
}
