package me.whereareiam.tabster.adapter.packetevents.tree;

import com.github.retrooper.packetevents.protocol.chat.Node;
import com.mojang.brigadier.tree.CommandNode;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

/**
 * What a node of a packet was, kept as the requirement of the Brigadier node made from it, which every copy of that node
 * takes along. The server has asked for the real requirement already, so everyone meets this one.
 */
@RequiredArgsConstructor
final class PacketNode implements Predicate<Void> {
	private final @NotNull Node node;

	@Override
	public boolean test(Void anyone) {
		return true;
	}

	/**
	 * Returns what a Brigadier node was made from.
	 */
	static @NotNull Node of(@NotNull CommandNode<Void> node) {
		if (node.getRequirement() instanceof PacketNode packet) return packet.node;

		throw new IllegalArgumentException(node.getName() + " was not made from a packet");
	}
}
