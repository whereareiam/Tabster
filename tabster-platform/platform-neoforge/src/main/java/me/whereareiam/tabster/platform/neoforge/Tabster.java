package me.whereareiam.tabster.platform.neoforge;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Stage;
import me.whereareiam.tabster.adapter.command.CommandRegistration;
import me.whereareiam.tabster.platform.neoforge.player.NeoForgePermissions;
import me.whereareiam.tabster.platform.neoforge.player.PlayerFilter;
import me.whereareiam.tabster.platform.neoforge.wiring.PlatformConfiguration;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The mod tabster on a dedicated server: makes its parts, opens the mixins' door and registers {@code /tabster} and the
 * groups' permissions. Group files that cannot be used stop the server's start, which would otherwise show every command.
 */
@Mod(value = Tabster.ID, dist = Dist.DEDICATED_SERVER)
public final class Tabster {
	/** Tabster's mod id. */
	public static final String ID = "tabster";

	/**
	 * Starts Tabster.
	 */
	public Tabster() {
		Injector injector = Guice.createInjector(Stage.PRODUCTION, new PlatformConfiguration(FMLPaths.CONFIGDIR.get().resolve(ID)));

		TabsterDoor.open(injector.getInstance(PlayerFilter.class));
		injector.getInstance(CommandRegistration.class).register();
		NeoForge.EVENT_BUS.addListener(injector.getInstance(NeoForgePermissions.class)::gather);
	}
}
