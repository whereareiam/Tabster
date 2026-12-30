package me.whereareiam.tabster.platform.neoforge.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.tree.RootCommandNode;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.brigadier.CommandTree;
import me.whereareiam.tabster.adapter.brigadier.ListedSuggestions;
import me.whereareiam.tabster.adapter.brigadier.TypedCommand;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.group.DefaultGroupService;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.common.reach.DefaultCommandReach;
import me.whereareiam.tabster.common.settings.ServerName;
import me.whereareiam.tabster.platform.common.player.Refusals;
import me.whereareiam.tabster.platform.neoforge.network.ClientCommandsPayload;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Decides about players' commands as the game sends, completes and runs them.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class PlayerFilter {
	private final DefaultGroupService groups;
	private final NeoForgePermissions permissions;
	private final ServerName name;
	private final Refusals refusals;

	// The groups that counted for each player when their client was last told of its commands.
	private final Map<UUID, CommandReach> told = new ConcurrentHashMap<>();

	/**
	 * Returns the commands a player's client is told of.
	 *
	 * @param player the player
	 * @param root   those the game would tell it of
	 * @param <S>    the client's side of a command's source
	 * @return those a group of the player shows
	 */
	public <S> @NotNull RootCommandNode<S> listed(@NotNull ServerPlayer player, @NotNull RootCommandNode<S> root) {
		List<CommandRules> active = groups.rules(new GamePlayer(player, permissions, name));
		CommandReach reach = DefaultCommandReach.into(active);
		told.put(player.getUUID(), reach);

		if (player.connection != null && player.connection.hasChannel(ClientCommandsPayload.TYPE))
			PacketDistributor.sendToPlayer(player, new ClientCommandsPayload(active));

		return CommandTree.listed(root, reach);
	}

	/**
	 * Tells whether a player's client knows other commands than they have by now.
	 *
	 * @param player the player
	 * @return whether other groups count for them than when it was told
	 */
	public boolean outdated(@NotNull ServerPlayer player) {
		CommandReach known = told.get(player.getUUID());

		return known != null && !known.equals(reach(player));
	}

	/**
	 * Forgets what a player's client was told.
	 *
	 * @param uniqueId the player, who left
	 */
	public void forget(@NotNull UUID uniqueId) {
		told.remove(uniqueId);
	}

	/**
	 * Tells whether a player may run a command they sent, and tells them when they may not.
	 *
	 * @param player the player
	 * @param parsed the command
	 * @return whether the game may run it
	 */
	public boolean admits(@NotNull ServerPlayer player, @NotNull ParseResults<CommandSourceStack> parsed) {
		if (TypedCommand.of(parsed, reach(player)).allowed()) return true;

		refusals.refuse(new GameSource(player.createCommandSourceStack()), parsed.getReader().getString());

		return false;
	}

	/**
	 * Completes a command for a player's client.
	 *
	 * @param player the player
	 * @param parsed the command so far
	 * @return the suggestions a group of the player shows
	 */
	public @NotNull CompletableFuture<Suggestions> suggested(
			@NotNull ServerPlayer player,
			@NotNull ParseResults<CommandSourceStack> parsed
	) {
		return ListedSuggestions.of(parsed, reach(player));
	}

	@NotNull CommandReach reach(@NotNull ServerPlayer player) {
		return groups.reach(new GamePlayer(player, permissions, name));
	}
}
