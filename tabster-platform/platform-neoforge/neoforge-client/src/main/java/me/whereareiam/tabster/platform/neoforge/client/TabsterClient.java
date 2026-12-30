package me.whereareiam.tabster.platform.neoforge.client;

import me.whereareiam.tabster.platform.neoforge.network.ClientCommandsPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.NotNull;

/**
 * The client side of Tabster on NeoForge: receives the server's active command rules and filters client-side mod
 * commands with them. Uses no server libraries, so clients need neither Attache nor Guice.
 */
@Mod(value = TabsterClient.ID, dist = Dist.CLIENT)
public final class TabsterClient {
	/** Tabster's mod id. */
	public static final String ID = "tabster";

	private final ClientCommandFilter filter = new ClientCommandFilter();

	/**
	 * Starts Tabster's client listener.
	 *
	 * @param modBus the mod's event bus
	 */
	public TabsterClient(@NotNull IEventBus modBus) {
		ClientCommandDoor.open(filter);
		modBus.addListener(this::registerPayloads);
		NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> filter.clear());
	}

	private void registerPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar("1").optional().playToClient(
				ClientCommandsPayload.TYPE,
				ClientCommandsPayload.STREAM_CODEC,
				(payload, context) -> context.enqueueWork(() -> filter.update(payload.reach()))
		);
	}
}
