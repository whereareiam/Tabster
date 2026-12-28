package me.whereareiam.tabster.group.model;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Singular;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A group of commands: whoever has it sees and runs what it lists, as far as the server lets them.
 *
 * <p>A command is written as it is typed, without its slash, and stands for everything that begins with it: {@code crew}
 * for every {@code /crew …}, {@code crew invite} for that subcommand alone. {@code *} is any one word, so {@code *} alone
 * is every command.</p>
 */
@Getter
@Builder
@ToString
@EqualsAndHashCode
public final class CommandGroup {
	private static final String PERMISSION = "tabster.group.";

	/** The group's name, that of its file. */
	private final @NotNull String id;
	/** Whether every player has it without being given it. */
	private final boolean everyone;
	/** The ids of the groups whoever has this one has as well. */
	@Singular
	private final @NotNull List<String> includes;
	/** The commands it lists. */
	@Singular
	private final @NotNull List<String> commands;
	/** What it leaves out of its own commands; another group may still list it. */
	@Singular("except")
	private final @NotNull List<String> except;

	/**
	 * Returns the permission that gives a player the group.
	 *
	 * @return {@code tabster.group.<id>}
	 */
	public @NotNull String permission() {
		return PERMISSION + id;
	}
}
