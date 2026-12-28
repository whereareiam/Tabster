package me.whereareiam.tabster.platform.bukkit.common.player;

import net.kyori.adventure.audience.Audience;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

/**
 * Whom texts are sent to: on Paper the players themselves, on Spigot what stands in for them.
 */
public interface Audiences {
	/**
	 * Returns whom a sender's texts go to.
	 *
	 * @param sender the sender
	 * @return their audience
	 */
	@NotNull Audience of(@NotNull CommandSender sender);

	/**
	 * Ends what stands in for them, as the plugin is disabled.
	 */
	void close();
}
