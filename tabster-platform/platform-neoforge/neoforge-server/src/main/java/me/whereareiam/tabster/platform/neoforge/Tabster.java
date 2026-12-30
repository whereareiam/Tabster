package me.whereareiam.tabster.platform.neoforge;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Stage;
import me.whereareiam.tabster.adapter.command.CommandRegistration;
import me.whereareiam.tabster.integration.statistics.TabsterStatistics;
import me.whereareiam.tabster.platform.neoforge.network.ClientCommandsPayload;
import me.whereareiam.tabster.platform.neoforge.player.CommandRefresh;
import me.whereareiam.tabster.platform.neoforge.player.NeoForgePermissions;
import me.whereareiam.tabster.platform.neoforge.player.PlayerFilter;
import me.whereareiam.tabster.platform.neoforge.wiring.NeoForgeStatistics;
import me.whereareiam.tabster.platform.neoforge.wiring.PlatformConfiguration;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.NotNull;

/**
 * The mod tabster on a dedicated server: makes its parts, opens the mixins' door and registers {@code /tabster} and the
 * permissions its groups ask about. Group files that cannot be used stop the server's start, which would otherwise show every command.
 */
@Mod(value = Tabster.ID, dist = Dist.DEDICATED_SERVER)
public final class Tabster {
	/** Tabster's mod id. */
	public static final String ID = "tabster";

	/**
	 * Starts Tabster.
	 *
	 * @param container the mod, as NeoForge knows it
	 * @param modBus    the mod's event bus
	 */
	public Tabster(@NotNull ModContainer container, @NotNull IEventBus modBus) {
		modBus.addListener(Tabster::registerPayloads);

		Injector injector = Guice.createInjector(Stage.PRODUCTION, new PlatformConfiguration(
				FMLPaths.CONFIGDIR.get().resolve(ID), new NeoForgeStatistics(this, container)));

		TabsterDoor.open(injector.getInstance(PlayerFilter.class));
		injector.getInstance(CommandRegistration.class).register();
		NeoForge.EVENT_BUS.addListener(injector.getInstance(NeoForgePermissions.class)::gather);

		CommandRefresh refresh = injector.getInstance(CommandRefresh.class);
		NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Post.class, refresh::tick);
		NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, refresh::leave);

		TabsterStatistics statistics = injector.getInstance(TabsterStatistics.class);
		NeoForge.EVENT_BUS.addListener(ServerStartedEvent.class, event -> statistics.start());
		NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> statistics.stop());
	}

	private static void registerPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar("1").optional().playToClient(
				ClientCommandsPayload.TYPE,
				ClientCommandsPayload.STREAM_CODEC,
				(payload, context) -> {
				}
		);
	}
}
