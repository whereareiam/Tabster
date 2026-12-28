package me.whereareiam.tabster.platform.velocity.player;

import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.command.CommandWord;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

/**
 * How far commands reach for a player on a proxy that filters its own alone: what it does not run itself is the server's, and
 * nothing is kept from the player there.
 */
@RequiredArgsConstructor
@EqualsAndHashCode(of = "groups")
public final class ProxyReach implements CommandReach {
	/** The reach of the player's groups, before a command's first word. */
	private final @NotNull CommandReach groups;
	/** Tells whether the proxy runs a command of a name. */
	private final @NotNull Predicate<String> own;

	@Override
	public @NotNull CommandReach then(@NotNull CommandWord word) {
		return own.test(word.text()) ? groups.then(word) : CommandReach.unlimited();
	}

	@Override
	public boolean allows() {
		return groups.allows();
	}

	// Any server's command may follow.
	@Override
	public boolean leadsOn() {
		return true;
	}

	@Override
	public boolean shows() {
		return true;
	}

	@Override
	public boolean allowsAll() {
		return groups.allowsAll();
	}

	@Override
	public boolean dependsOnValue(@NotNull CommandWord argument) {
		return groups.dependsOnValue(argument);
	}
}
