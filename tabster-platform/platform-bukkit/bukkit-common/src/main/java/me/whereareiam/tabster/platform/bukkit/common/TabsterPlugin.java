package me.whereareiam.tabster.platform.bukkit.common;

import me.whereareiam.attache.LibraryManager;
import me.whereareiam.tabster.platform.common.wiring.Libraries;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.logging.Level;

/**
 * The plugin Tabster: loads its libraries, then starts it. When that fails, for a group file that cannot be used or a library
 * that cannot be downloaded, the server stops, since it would otherwise show every command.
 */
public abstract class TabsterPlugin extends JavaPlugin {
	private @Nullable BukkitTabster tabster;

	/**
	 * Begins to load libraries the way this platform does.
	 *
	 * @return what loads them
	 */
	protected abstract @NotNull LibraryManager libraries();

	/**
	 * Makes Tabster's parts, once the libraries are there.
	 *
	 * @return Tabster, not started yet
	 */
	protected abstract @NotNull BukkitTabster make();

	@Override
	public void onEnable() {
		try {
			Libraries.load(libraries());
			tabster = make();
			tabster.start();
		} catch (RuntimeException | LinkageError failure) {
			getLogger().log(Level.SEVERE, "Tabster cannot start, so the server stops: it would show every command", failure);
			getServer().shutdown();
		}
	}

	@Override
	public void onDisable() {
		if (tabster != null) tabster.stop();
	}
}
