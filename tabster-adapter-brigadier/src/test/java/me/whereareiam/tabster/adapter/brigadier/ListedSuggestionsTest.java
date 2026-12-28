package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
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

	// Brigadier completes a command itself for whoever may use everything; both must agree.
	@Test
	void whoMayUseEverythingIsSuggestedWhatBrigadierSuggests() {
		for (String typed : List.of("", "c", "crew", "crew ", "crew i", "crew invite Al", "tell ", "execute ", "execute ru",
				"execute run ", "execute as 1 run e", "nonsense ", "msg hello")) {
			ParseResults<Boolean> parsed = server.parse(typed, true);

			assertEquals(texts(server.getCompletionSuggestions(parsed).join()), suggested(typed, "*"), typed);
		}
	}

	private List<String> suggested(String typed, String... listed) {
		return texts(ListedSuggestions.of(server.parse(typed, true), Trees.listing(listed)).join());
	}

	private static List<String> texts(Suggestions suggestions) {
		return suggestions.getList().stream().map(Suggestion::getText).toList();
	}
}
