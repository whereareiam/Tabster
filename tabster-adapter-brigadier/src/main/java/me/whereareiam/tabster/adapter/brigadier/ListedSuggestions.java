package me.whereareiam.tabster.adapter.brigadier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.SuggestionContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

/**
 * Completes a command as {@link CommandDispatcher#getCompletionSuggestions(ParseResults)} does, asking only what a
 * player's groups show.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ListedSuggestions {
	/**
	 * Completes a command at its end.
	 *
	 * @param parsed what Brigadier read of it
	 * @param start  the reach of the player's groups before a command's first word
	 * @param <S>    who types it
	 * @return the suggestions, none where nothing listed goes on from there
	 */
	public static <S> @NotNull CompletableFuture<Suggestions> of(@NotNull ParseResults<S> parsed, @NotNull CommandReach start) {
		String typed = parsed.getReader().getString();
		SuggestionContext<S> cursor = parsed.getContext().findSuggestionContext(typed.length());
		CommandReach reach = TypedCommand.before(cursor.startPos, parsed, start).reach();
		CommandContext<S> context = parsed.getContext().build(typed);
		int from = Math.min(cursor.startPos, typed.length());

		List<CompletableFuture<Suggestions>> asked = new ArrayList<>();
		for (CommandNode<S> child : cursor.parent.getChildren())
			if (reach.then(NodeWords.untyped(child, cursor.parent)).shows())
				asked.add(ask(child, context, new SuggestionsBuilder(typed, typed.toLowerCase(Locale.ROOT), from))
						.thenApply(suggestions -> shown(suggestions, child, reach, typed, from)));

		return CompletableFuture.allOf(asked.toArray(CompletableFuture[]::new))
				.thenApply(done -> Suggestions.merge(typed, asked.stream().map(CompletableFuture::join).toList()));
	}

	/**
	 * Tells which suggestions somebody else made for a command a player gets.
	 *
	 * @param parsed what Brigadier read of the command
	 * @param start  the reach of the player's groups before a command's first word
	 * @param <S>    who types it
	 * @return whether a suggestion leads to something listed
	 */
	public static <S> @NotNull Predicate<Suggestion> shown(@NotNull ParseResults<S> parsed, @NotNull CommandReach start) {
		if (start.allowsAll()) return suggestion -> true;

		String typed = parsed.getReader().getString();
		SuggestionContext<S> cursor = parsed.getContext().findSuggestionContext(typed.length());
		CommandReach reach = TypedCommand.before(cursor.startPos, parsed, start).reach();

		return suggestion -> {
			String completed = suggestion.apply(typed);

			return completed.length() > cursor.startPos && shows(reach, cursor.parent, completed.substring(cursor.startPos));
		};
	}

	// A subcommand of that name is meant before an argument with it as a value, as Brigadier reads it.
	private static boolean shows(CommandReach reach, CommandNode<?> parent, String text) {
		CommandNode<?> named = parent.getChild(text);
		if (named instanceof LiteralCommandNode<?>) return NodeWords.typed(reach, named, text).shows();

		return parent.getChildren().stream()
				.filter(ArgumentCommandNode.class::isInstance)
				.anyMatch(argument -> NodeWords.typed(reach, argument, text).shows());
	}

	// A suggestion may complete only the end of a value, such as that of a selector, so it is judged with what is before it.
	private static Suggestions shown(Suggestions suggestions, CommandNode<?> node, CommandReach reach, String typed, int from) {
		List<Suggestion> shown = suggestions.getList().stream()
				.filter(suggestion -> NodeWords.typed(reach, node, suggestion.apply(typed).substring(from)).shows())
				.toList();

		return new Suggestions(suggestions.getRange(), shown);
	}

	// An argument that cannot complete what was typed says so with an exception, which Brigadier takes for no suggestions.
	private static <S> CompletableFuture<Suggestions> ask(CommandNode<S> node, CommandContext<S> context, SuggestionsBuilder builder) {
		try {
			return node.listSuggestions(context, builder);
		} catch (CommandSyntaxException exception) {
			return Suggestions.empty();
		}
	}
}
