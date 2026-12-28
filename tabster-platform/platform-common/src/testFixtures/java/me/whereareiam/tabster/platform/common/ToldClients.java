package me.whereareiam.tabster.platform.common;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.RootCommandNode;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.adapter.brigadier.client.ClientTrees;
import me.whereareiam.tabster.adapter.brigadier.client.SentCommands;
import me.whereareiam.tabster.command.CommandReach;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

/**
 * Clients whose server has some commands without arguments, and who note what they are sent.
 */
public final class ToldClients implements ClientCommands {
	private final ClientTrees<Void> trees = new ClientTrees<>();
	private final Function<UUID, CommandReach> reach;
	private final List<UUID> sent = new ArrayList<>();

	/**
	 * Begins without clients.
	 *
	 * @param reach how far commands reach for a player as they are sent theirs
	 */
	public ToldClients(@NotNull Function<UUID, CommandReach> reach) {
		this.reach = reach;
	}

	/**
	 * Has the server tell a client of its commands.
	 *
	 * @param player the client's player
	 * @param names  the commands
	 */
	public void tell(@NotNull UUID player, @NotNull String... names) {
		RootCommandNode<Void> root = new RootCommandNode<>();
		for (String name : names) root.addChild(LiteralArgumentBuilder.<Void>literal(name).executes(run -> 1).build());

		trees.keep(player, root);
	}

	/**
	 * Returns who was sent their commands, in order.
	 */
	public @NotNull List<UUID> sent() {
		return sent;
	}

	@Override
	public void open() {
	}

	@Override
	public void close() {
	}

	@Override
	public @NotNull SentCommands<Void> of(@NotNull UUID player) {
		return trees.of(player);
	}

	@Override
	public void send(@NotNull UUID player) {
		trees.tell(player, reach.apply(player));
		sent.add(player);
	}

	@Override
	public boolean outdated(@NotNull UUID player, @NotNull CommandReach now) {
		return trees.outdated(player, now);
	}

	@Override
	public void forget(@NotNull UUID player) {
		trees.forget(player);
	}
}
