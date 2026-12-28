package me.whereareiam.tabster.platform.bukkit.spigot;

import me.whereareiam.attache.LibraryManager;
import me.whereareiam.attache.platform.bukkit.BukkitLibraryManager;
import me.whereareiam.tabster.platform.bukkit.common.BukkitTabster;
import me.whereareiam.tabster.platform.bukkit.common.TabsterPlugin;
import me.whereareiam.tabster.platform.common.wiring.Libraries;
import org.jetbrains.annotations.NotNull;

/**
 * The plugin Tabster on Spigot.
 */
public final class SpigotTabster extends TabsterPlugin {
	@Override
	protected @NotNull LibraryManager libraries() {
		return new BukkitLibraryManager(this, Libraries.FOLDER);
	}

	@Override
	protected @NotNull BukkitTabster make() {
		return SpigotConfiguration.tabster(this);
	}
}
