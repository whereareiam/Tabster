package me.whereareiam.tabster.adapter.packetevents;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.netty.channel.ChannelHelper;
import com.github.retrooper.packetevents.protocol.chat.Node;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDeclareCommands;
import com.mojang.brigadier.tree.RootCommandNode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.brigadier.client.ClientCommands;
import me.whereareiam.tabster.adapter.brigadier.client.ClientTrees;
import me.whereareiam.tabster.adapter.brigadier.client.SentCommands;
import me.whereareiam.tabster.adapter.packetevents.tree.ReadTree;
import me.whereareiam.tabster.adapter.packetevents.tree.WrittenTree;
import me.whereareiam.tabster.command.CommandReach;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * The commands of players' clients on a platform that sends them in packets.
 */
@RequiredArgsConstructor
public final class PacketClientCommands implements ClientCommands {
	/** How far commands reach for a player, asked on the network's threads; empty while nobody can tell yet. */
	private final @NotNull Function<UUID, Optional<CommandReach>> reach;

	private final ClientTrees<Void> trees = new ClientTrees<>();
	private final Map<UUID, User> clients = new ConcurrentHashMap<>();
	@Getter(AccessLevel.PACKAGE)
	private final CompletionRequests requests = new CompletionRequests();
	private final CommandPackets packets = new CommandPackets(this);

	@Override
	public void open() {
		PacketEvents.getAPI().getEventManager().registerListener(packets);
	}

	@Override
	public void close() {
		PacketEvents.getAPI().getEventManager().unregisterListener(packets);
	}

	@Override
	public @NotNull SentCommands<Void> of(@NotNull UUID player) {
		return trees.of(player);
	}

	@Override
	public void send(@NotNull UUID player) {
		User client = clients.get(player);
		if (client == null) return;

		// On the thread that passes on what the server sends, or its newer commands could overtake these.
		ChannelHelper.runInEventLoop(client.getChannel(), () -> sendListed(client));
	}

	@Override
	public boolean outdated(@NotNull UUID player, @NotNull CommandReach now) {
		return trees.outdated(player, now);
	}

	@Override
	public void forget(@NotNull UUID player) {
		trees.forget(player);
		clients.remove(player);
		requests.forget(player);
	}

	/**
	 * Takes the commands the server tells a client of.
	 *
	 * @param client the client
	 * @param packet the server's commands
	 * @return those the player's groups show, or empty while nobody can tell; they are sent once somebody can
	 */
	@NotNull Optional<List<Node>> receive(@NotNull User client, @NotNull WrapperPlayServerDeclareCommands packet) {
		UUID player = client.getUUID();
		clients.put(player, client);
		trees.keep(player, ReadTree.of(packet.getNodes(), packet.getRootIndex()));

		return listed(player);
	}

	/**
	 * Tells how far commands reach for a player, for what the server suggests them.
	 */
	@NotNull Optional<CommandReach> reach(@NotNull UUID player) {
		return reach.apply(player);
	}

	// Silently, since this is already what the player's groups show.
	private void sendListed(User client) {
		listed(client.getUUID())
				.ifPresent(nodes -> client.sendPacketSilently(new WrapperPlayServerDeclareCommands(nodes, WrittenTree.ROOT)));
	}

	private Optional<List<Node>> listed(UUID player) {
		return reach.apply(player).flatMap(now -> trees.tell(player, now).map(commands -> {
			RootCommandNode<Void> root = new RootCommandNode<>();
			commands.list(root, now);

			return WrittenTree.of(root);
		}));
	}
}
