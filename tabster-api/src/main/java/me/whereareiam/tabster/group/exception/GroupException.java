package me.whereareiam.tabster.group.exception;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The group files cannot be used: one cannot be read, or what they say does not fit together. Its message names the file
 * or the group and what is wrong with it.
 */
public class GroupException extends RuntimeException {
	/**
	 * Tells what is wrong with the groups.
	 *
	 * @param message the file or group, and what is wrong
	 */
	public GroupException(@NotNull String message) {
		this(message, null);
	}

	/**
	 * Tells why a file cannot be read.
	 *
	 * @param message the file, and what is wrong
	 * @param cause   what reading it failed with
	 */
	public GroupException(@NotNull String message, @Nullable Throwable cause) {
		super(message, cause);
	}
}
