package me.whereareiam.tabster.adapter.packetevents;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.PacketEventsAPI;
import com.github.retrooper.packetevents.injector.ChannelInjector;
import com.github.retrooper.packetevents.manager.player.PlayerManager;
import com.github.retrooper.packetevents.manager.protocol.ProtocolManager;
import com.github.retrooper.packetevents.manager.server.ServerManager;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.netty.NettyManager;

/**
 * PacketEvents without a server, which knows the names of the game's arguments and nothing else.
 */
public final class WithoutServer extends PacketEventsAPI<Void> {
	/**
	 * Makes it the one every packet asks.
	 */
	public static void install() {
		PacketEvents.setAPI(new WithoutServer());
	}

	@Override
	public ServerManager getServerManager() {
		return () -> ServerVersion.V_1_21_11;
	}

	@Override
	public boolean isLoaded() {
		return true;
	}

	@Override
	public boolean isInitialized() {
		return true;
	}

	@Override
	public boolean isTerminated() {
		return false;
	}

	@Override
	public void load() {
	}

	@Override
	public void init() {
	}

	@Override
	public void terminate() {
	}

	@Override
	public Void getPlugin() {
		return null;
	}

	@Override
	public ProtocolManager getProtocolManager() {
		throw new UnsupportedOperationException("There is no server");
	}

	@Override
	public PlayerManager getPlayerManager() {
		throw new UnsupportedOperationException("There is no server");
	}

	@Override
	public NettyManager getNettyManager() {
		throw new UnsupportedOperationException("There is no server");
	}

	@Override
	public ChannelInjector getInjector() {
		throw new UnsupportedOperationException("There is no server");
	}
}
