package me.whereareiam.tabster.platform.bukkit.paper.player;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import lombok.Getter;
import me.whereareiam.tabster.platform.bukkit.common.player.BukkitSource;
import org.jetbrains.annotations.NotNull;

/**
 * Whoever runs a command, with what Paper's Brigadier knows of them.
 */
@Getter
public final class StackSource extends BukkitSource {
	/** Paper's own side of it. */
	private final @NotNull CommandSourceStack stack;

	/**
	 * Wraps a source.
	 *
	 * @param stack Paper's own side of it
	 */
	public StackSource(@NotNull CommandSourceStack stack) {
		super(stack.getSender(), stack.getSender());
		this.stack = stack;
	}
}
