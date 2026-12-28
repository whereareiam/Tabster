package me.whereareiam.tabster.command;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * The reach of a player whom nothing is kept from, whatever words follow.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class UnlimitedReach implements CommandReach {
	static final CommandReach INSTANCE = new UnlimitedReach();

	@Override
	public @NotNull CommandReach then(@NotNull CommandWord word) {
		return this;
	}

	@Override
	public boolean allows() {
		return true;
	}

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
		return true;
	}

	@Override
	public boolean dependsOnValue(@NotNull CommandWord argument) {
		return false;
	}
}
