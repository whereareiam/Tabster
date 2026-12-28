package me.whereareiam.tabster.platform.bukkit.paper;

import me.whereareiam.attache.LibraryManager;
import me.whereareiam.attache.platform.paper.PaperLibraryManager;
import me.whereareiam.tabster.platform.bukkit.common.BukkitTabster;
import me.whereareiam.tabster.platform.bukkit.common.TabsterPlugin;
import me.whereareiam.tabster.platform.common.wiring.Libraries;
import org.jetbrains.annotations.NotNull;

/**
 * The plugin Tabster on Paper.
 */
public final class PaperTabster extends TabsterPlugin {
	@Override
	protected @NotNull LibraryManager libraries() {
		return new PaperLibraryManager(this, Libraries.FOLDER);
	}

	@Override
	protected @NotNull BukkitTabster make() {
		return PaperConfiguration.tabster(this);
	}
}
