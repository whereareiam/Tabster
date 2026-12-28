package me.whereareiam.tabster.adapter.packetevents;

import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientTabComplete;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDeclareCommands;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTabComplete;
import com.mojang.brigadier.context.StringRange;
import com.mojang.brigadier.suggestion.Suggestion;
import me.whereareiam.tabster.adapter.packetevents.tree.WrittenTree;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * Leaves in the packets a server sends a player's client only the commands and suggestions their groups show. A packet that
 * cannot be read is not sent at all, so a failure never shows a hidden command.
 */
final class CommandPackets extends PacketListenerAbstract {
	private final PacketClientCommands clients;

	CommandPackets(@NotNull PacketClientCommands clients) {
		// After the other plugins, which may add commands of their own.
		super(PacketListenerPriority.HIGHEST);
		this.clients = clients;
	}

	@Override
	public void onPacketReceive(PacketReceiveEvent event) {
		if (event.getPacketType() != PacketType.Play.Client.TAB_COMPLETE) return;

		WrapperPlayClientTabComplete request = new WrapperPlayClientTabComplete(event);
		request.getTransactionId().ifPresent(id -> clients.requests().add(event.getUser().getUUID(), id, request.getText()));
	}

	@Override
	public void onPacketSend(PacketSendEvent event) {
		if (event.isCancelled()) return;
		if (event.getPacketType() == PacketType.Play.Server.DECLARE_COMMANDS) commands(event);
		if (event.getPacketType() == PacketType.Play.Server.TAB_COMPLETE) suggestions(event);
	}

	private void commands(PacketSendEvent event) {
		event.setCancelled(true);
		WrapperPlayServerDeclareCommands packet = new WrapperPlayServerDeclareCommands(event);

		clients.receive(event.getUser(), packet).ifPresent(nodes -> {
			packet.setNodes(nodes);
			packet.setRootIndex(WrittenTree.ROOT);
			event.markForReEncode(true);
			event.setCancelled(false);
		});
	}

	private void suggestions(PacketSendEvent event) {
		event.setCancelled(true);
		WrapperPlayServerTabComplete packet = new WrapperPlayServerTabComplete(event);

		packet.setCommandMatches(shown(event.getUser().getUUID(), packet));
		event.markForReEncode(true);
		event.setCancelled(false);
	}

	// A client before Minecraft 1.13 says nothing of what it asked for, so it gets no answer.
	private List<WrapperPlayServerTabComplete.CommandMatch> shown(UUID player, WrapperPlayServerTabComplete packet) {
		String typed = packet.getTransactionId().flatMap(id -> clients.requests().take(player, id)).orElse(null);
		WrapperPlayServerTabComplete.CommandRange range = packet.getCommandRange().orElse(null);
		if (typed == null || range == null || range.getEnd() > typed.length()) return new ArrayList<>();

		StringRange place = StringRange.between(range.getBegin(), range.getEnd());
		Predicate<Suggestion> shown = clients.reach(player)
				.map(reach -> clients.of(player).shown(typed, reach))
				.orElse(suggestion -> false);

		return new ArrayList<>(packet.getCommandMatches().stream()
				.filter(match -> shown.test(new Suggestion(place, match.getText())))
				.toList());
	}
}
