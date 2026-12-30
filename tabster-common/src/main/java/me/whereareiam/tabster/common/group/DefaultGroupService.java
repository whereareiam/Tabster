package me.whereareiam.tabster.common.group;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.common.condition.ConditionReading;
import me.whereareiam.tabster.common.reach.CommandRules;
import me.whereareiam.tabster.common.reach.DefaultCommandReach;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.GroupService;
import me.whereareiam.tabster.group.exception.GroupException;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The groups from {@link GroupFiles}, read as Tabster starts. Files that cannot be used stop the start: a server that ran
 * on without them would show every command.
 */
@Singleton
@Slf4j(topic = "Tabster")
public final class DefaultGroupService implements GroupService {
	private final GroupFiles files;
	private final ConditionReading conditions;
	// The failures that were logged, each of which would otherwise come again with every command.
	private final Set<String> known = ConcurrentHashMap.newKeySet();
	private volatile GroupCatalog catalog;

	@Inject
	DefaultGroupService(@NotNull GroupFiles files, @NotNull ConditionReading conditions) {
		this.files = files;
		this.conditions = conditions;
		this.catalog = read();
	}

	@Override
	public @NotNull List<String> groups() {
		return catalog.ids();
	}

	@Override
	public @NotNull List<String> permissions() {
		return catalog.permissions();
	}

	// Without an answer nobody knows which groups count, one that blocks something among them, so nothing is allowed.
	@Override
	public @NotNull CommandReach reach(@NotNull GroupHolder holder) {
		try {
			return catalog.reach(holder);
		} catch (GroupException failure) {
			if (known.add(failure.getMessage())) log.error("Players have no commands while a condition fails", failure);

			return DefaultCommandReach.nowhere();
		}
	}

	/**
	 * Lists the command rules of every group whose conditions the holder meets now.
	 *
	 * @param holder who may have groups
	 * @return the active group rules, empty while a condition fails
	 */
	public @NotNull List<CommandRules> rules(@NotNull GroupHolder holder) {
		try {
			return catalog.rules(holder);
		} catch (GroupException failure) {
			if (known.add(failure.getMessage())) log.error("Players have no commands while a condition fails", failure);

			return List.of();
		}
	}

	@Override
	public void reload() {
		catalog = read();
		known.clear();
	}

	private GroupCatalog read() {
		return new GroupCatalog(files.read(), conditions.begin());
	}
}
