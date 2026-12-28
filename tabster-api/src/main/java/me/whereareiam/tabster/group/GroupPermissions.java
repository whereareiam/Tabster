package me.whereareiam.tabster.group;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The groups' permissions as the platform knows them.
 */
@FunctionalInterface
public interface GroupPermissions {
	/**
	 * Lists the groups nobody can be given yet, since the platform learns of permissions only while it starts.
	 *
	 * @return their ids, none where the platform takes a new permission at once
	 */
	@NotNull List<String> awaitingRestart();
}
