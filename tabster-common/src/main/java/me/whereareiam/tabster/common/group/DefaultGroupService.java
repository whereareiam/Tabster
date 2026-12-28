package me.whereareiam.tabster.common.group;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.GroupService;
import me.whereareiam.tabster.group.model.CommandGroup;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The groups from {@link GroupFiles}, read as Tabster starts. Files that cannot be used stop the start: a server that ran
 * on without them would show every command.
 */
@Singleton
public final class DefaultGroupService implements GroupService {
	private final GroupFiles files;
	private volatile GroupCatalog catalog;

	@Inject
	DefaultGroupService(@NotNull GroupFiles files) {
		this.files = files;
		this.catalog = new GroupCatalog(files.read());
	}

	@Override
	public @NotNull List<CommandGroup> groups() {
		return catalog.groups();
	}

	@Override
	public @NotNull CommandReach reach(@NotNull GroupHolder holder) {
		return catalog.reach(holder);
	}

	@Override
	public void reload() {
		catalog = new GroupCatalog(files.read());
	}
}
