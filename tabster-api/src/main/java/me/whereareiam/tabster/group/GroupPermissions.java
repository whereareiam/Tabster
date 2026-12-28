package me.whereareiam.tabster.group;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The permissions the groups ask about, as the platform knows them.
 */
@FunctionalInterface
public interface GroupPermissions {
	/**
	 * Lists the permissions nobody can be given yet, since the platform learns of permissions only while it starts.
	 *
	 * @return the permissions, none where the platform takes a new one at once
	 */
	@NotNull List<String> awaitingRestart();
}
