package me.whereareiam.tabster.platform.neoforge.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.tabster.adapter.brigadier.CommandTree;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.platform.neoforge.mixin.ClientCommandHandlerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.neoforged.neoforge.client.ClientCommandHandler;
import net.neoforged.neoforge.client.ClientCommandSourceStack;
import net.neoforged.neoforge.server.command.CommandHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Filters NeoForge's client command tree with the {@link CommandReach} sent by a Tabster server. While connected to a
 * server without Tabster, or in singleplayer, no reach is held and all client commands stay available.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ClientCommandFilter {
	private static @Nullable CommandReach reach;
	private static @Nullable RootCommandNode<CommandSourceStack> unfilteredClient;
	private static @Nullable RootCommandNode<SharedSuggestionProvider> lastServer;

	/**
	 * Filters a client command root with the current reach.
	 *
	 * @param root the unfiltered client command root
	 * @return the filtered root, or {@code root} unchanged when no reach is active
	 */
	public static @NotNull RootCommandNode<CommandSourceStack> filter(@NotNull RootCommandNode<CommandSourceStack> root) {
		CommandReach current = reach;
		if (current == null) return root;

		return CommandTree.listed(root, current);
	}

	/**
	 * Records the latest unfiltered client and server trees during {@link ClientCommandHandler#mergeServerCommands} and
	 * returns the filtered client root to merge into suggestions.
	 *
	 * @param clientRoot the unfiltered client command root
	 * @param serverRoot the server command root
	 * @return the filtered client root
	 */
	public static @NotNull RootCommandNode<CommandSourceStack> merge(
			@NotNull RootCommandNode<CommandSourceStack> clientRoot,
			@NotNull RootCommandNode<SharedSuggestionProvider> serverRoot
	) {
		unfilteredClient = clientRoot;
		lastServer = serverRoot;

		return filter(clientRoot);
	}

	/**
	 * Applies a new reach from the server and rebuilds the active client and suggestion dispatchers when already merged.
	 *
	 * @param next the new reach from Tabster
	 */
	public static void update(@NotNull CommandReach next) {
		reach = next;
		RootCommandNode<CommandSourceStack> clientRoot = unfilteredClient;
		RootCommandNode<SharedSuggestionProvider> serverRoot = lastServer;
		if (clientRoot == null || serverRoot == null) return;

		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		if (connection == null) return;

		RootCommandNode<CommandSourceStack> filtered = filter(clientRoot);
		CommandDispatcher<CommandSourceStack> clientDispatcher = new CommandDispatcher<>(filtered);
		ClientCommandHandlerAccessor.tabster$setCommands(clientDispatcher);

		CommandDispatcher<SharedSuggestionProvider> merged = new CommandDispatcher<>();
		copy(serverRoot, merged.getRoot());
		CommandHelper.mergeCommandNode(filtered, merged.getRoot(), new IdentityHashMap<>(),
				ClientCommandHandler.getSource(), context -> 0, suggestions -> wrapSuggestions(suggestions, clientDispatcher));
		connection.commands = merged;
	}

	/**
	 * Clears the active reach and cached trees when leaving a server.
	 */
	public static void clear() {
		reach = null;
		unfilteredClient = null;
		lastServer = null;
	}

	@SuppressWarnings("unchecked")
	private static SuggestionProvider<SharedSuggestionProvider> wrapSuggestions(
			SuggestionProvider<CommandSourceStack> suggestions,
			CommandDispatcher<CommandSourceStack> clientDispatcher
	) {
		SuggestionProvider<SharedSuggestionProvider> swapped = SuggestionProviders
				.safelySwap((SuggestionProvider<SharedSuggestionProvider>) (SuggestionProvider<?>) suggestions);
		if (swapped != SuggestionProviders.ASK_SERVER) return swapped;

		return (context, builder) -> {
			ClientCommandSourceStack source = ClientCommandHandler.getSource();
			StringReader reader = new StringReader(context.getInput());
			if (reader.canRead() && reader.peek() == '/') reader.skip();

			ParseResults<CommandSourceStack> parse = clientDispatcher.parse(reader, source);
			return clientDispatcher.getCompletionSuggestions(parse);
		};
	}

	private static <S> void copy(CommandNode<S> sourceNode, CommandNode<S> resultNode) {
		Map<CommandNode<S>, CommandNode<S>> copied = new IdentityHashMap<>();
		copied.put(sourceNode, resultNode);
		for (CommandNode<S> child : sourceNode.getChildren()) {
			CommandNode<S> node = copied.computeIfAbsent(child, inner -> {
				ArgumentBuilder<S, ?> builder = inner.createBuilder();
				CommandNode<S> innerCopy = builder.build();
				copy(inner, innerCopy);
				return innerCopy;
			});
			resultNode.addChild(node);
		}
	}
}
