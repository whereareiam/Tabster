package me.whereareiam.tabster.platform.bukkit.spigot;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import me.whereareiam.tabster.platform.bukkit.common.player.Audiences;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

/**
 * What stands in for Spigot's senders, who know no Adventure.
 */
@Singleton
final class SpigotAudiences implements Audiences {
	/** Adventure's own side of it. */
	@Getter
	private final @NotNull BukkitAudiences audiences;

	@Inject
	SpigotAudiences(@NotNull Plugin plugin) {
		this.audiences = BukkitAudiences.create(plugin);
	}

	@Override
	public @NotNull Audience of(@NotNull CommandSender sender) {
		return audiences.sender(sender);
	}

	@Override
	public void close() {
		audiences.close();
	}
}
