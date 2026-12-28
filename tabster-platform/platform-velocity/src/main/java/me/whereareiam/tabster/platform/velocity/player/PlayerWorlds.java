package me.whereareiam.tabster.platform.velocity.player;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerJoinGame;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerRespawn;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The world each player is in on their server, which the proxy learns from what the server tells their client.
 */
@Singleton
public final class PlayerWorlds extends PacketListenerAbstract {
	private final Map<UUID, String> worlds = new ConcurrentHashMap<>();

	@Inject
	PlayerWorlds() {
		super(PacketListenerPriority.MONITOR);
	}

	/**
	 * Begins to listen.
	 */
	public void open() {
		PacketEvents.getAPI().getEventManager().registerListener(this);
	}

	/**
	 * Listens no more.
	 */
	public void close() {
		PacketEvents.getAPI().getEventManager().unregisterListener(this);
	}

	@Override
	public void onPacketSend(PacketSendEvent event) {
		UUID player = event.getUser().getUUID();
		if (event.getPacketType() == PacketType.Play.Server.JOIN_GAME)
			worlds.put(player, new WrapperPlayServerJoinGame(event).getWorldName());
		if (event.getPacketType() == PacketType.Play.Server.RESPAWN)
			new WrapperPlayServerRespawn(event).getWorldName().ifPresent(world -> worlds.put(player, world));
	}

	/**
	 * Returns a player's world.
	 *
	 * @param player the player's id
	 * @return the world, such as {@code minecraft:the_nether}, or empty before their server told
	 */
	public @NotNull Optional<String> of(@NotNull UUID player) {
		return Optional.ofNullable(worlds.get(player));
	}

	void forget(@NotNull UUID player) {
		worlds.remove(player);
	}
}
