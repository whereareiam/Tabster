package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.reach.CommandRules;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListedSuggestionsTest {
	private final CommandDispatcher<Boolean> server = Trees.server();

	@Test
	void onlyListedCommandsAreSuggested() {
		assertEquals(List.of("crew", "msg"), suggested("", "crew invite", "msg"));
		assertEquals(List.of("invite"), suggested("crew ", "crew invite"));
		assertEquals(List.of(), suggested("cr", "msg"));
		assertEquals(List.of(), suggested("crew ", "msg"));
	}

	@Test
	void aCommandInsideAnotherIsSuggestedFromItsFirstWord() {
		assertEquals(List.of("crew", "execute"), suggested("execute run ", "execute", "crew"));
		assertEquals(List.of("as", "run"), suggested("execute as 1 ", "execute", "crew"));
		assertEquals(List.of("invite"), suggested("execute as 1 run crew ", "execute", "crew invite"));
	}

	@Test
	void whatIsUnlistedOrBlockedIsNotSuggested() {
		CommandReach reach = Trees.reach(CommandRules.builder().commands(Trees.rules("*"))
				.unlisted(Trees.rules("msg", "crew admin")).blocked(Trees.rules("tell", "mode creative")));

		assertEquals(List.of("crew", "execute", "mode", "stop"), suggested("", reach));
		assertEquals(List.of("invite"), suggested("crew ", reach));
		assertEquals(List.of("survival"), suggested("mode ", reach));
		assertEquals(List.of("survival"), suggested("mode ", "mode survival"));
	}

	// Brigadier completes a command itself for whoever may use everything; both must agree.
	@Test
	void whoMayUseEverythingIsSuggestedWhatBrigadierSuggests() {
		for (String typed : List.of("", "c", "crew", "crew ", "crew i", "crew invite Al", "tell ", "execute ", "execute ru",
				"execute run ", "execute as 1 run e", "nonsense ", "msg hello", "mode ", "mode cre")) {
			ParseResults<Boolean> parsed = server.parse(typed, true);

			assertEquals(texts(server.getCompletionSuggestions(parsed).join()), suggested(typed, "*"), typed);
		}
	}

	private List<String> suggested(String typed, String... listed) {
		return suggested(typed, Trees.listing(listed));
	}

	private List<String> suggested(String typed, CommandReach reach) {
		return texts(ListedSuggestions.of(server.parse(typed, true), reach).join());
	}

	private static List<String> texts(Suggestions suggestions) {
		return suggestions.getList().stream().map(Suggestion::getText).toList();
	}
}
