package me.whereareiam.tabster.platform.velocity;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import jakarta.inject.Inject;
import me.whereareiam.attache.platform.velocity.VelocityLibraryManager;
import me.whereareiam.tabster.platform.common.wiring.Libraries;
import me.whereareiam.tabster.platform.velocity.wiring.VelocityConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.nio.file.Path;

/**
 * The plugin tabster: loads its libraries, then starts it. When that fails, for a group file that cannot be used or a library
 * that cannot be downloaded, the proxy stops, since it would otherwise show every command.
 */
public final class VelocityTabster {
	private final ProxyServer proxy;
	private final PluginContainer container;
	private final Logger logger;
	private final Path folder;
	private @Nullable ProxyTabster tabster;

	/**
	 * Takes what Velocity hands its plugins.
	 *
	 * @param proxy     the proxy
	 * @param container the plugin, as Velocity knows it
	 * @param logger    the plugin's logger
	 * @param folder    the plugin's folder
	 */
	@Inject
	public VelocityTabster(
			@NotNull ProxyServer proxy,
			@NotNull PluginContainer container,
			@NotNull Logger logger,
			@NotNull @DataDirectory Path folder
	) {
		this.proxy = proxy;
		this.container = container;
		this.logger = logger;
		this.folder = folder;
	}

	/**
	 * Starts Tabster.
	 *
	 * @param event the proxy's start
	 */
	@Subscribe
	public void start(@NotNull ProxyInitializeEvent event) {
		try {
			Libraries.load(new VelocityLibraryManager(proxy, container, logger, folder, Libraries.FOLDER));
			tabster = VelocityConfiguration.tabster(proxy, container, logger, folder);
			tabster.start();
		} catch (RuntimeException | LinkageError failure) {
			logger.error("Tabster cannot start, so the proxy stops: it would show every command", failure);
			proxy.shutdown();
		}
	}

	/**
	 * Ends Tabster.
	 *
	 * @param event the proxy's end
	 */
	@Subscribe
	public void stop(@NotNull ProxyShutdownEvent event) {
		if (tabster != null) tabster.stop();
	}
}
