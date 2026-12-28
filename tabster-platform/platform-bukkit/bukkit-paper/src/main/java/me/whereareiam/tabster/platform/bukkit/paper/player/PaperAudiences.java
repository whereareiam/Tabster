package me.whereareiam.tabster.platform.bukkit.paper.player;

import com.google.inject.Singleton;
import me.whereareiam.tabster.platform.bukkit.common.player.Audiences;
import net.kyori.adventure.audience.Audience;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

/**
 * Paper's senders, who take texts themselves.
 */
@Singleton
public final class PaperAudiences implements Audiences {
	@Override
	public @NotNull Audience of(@NotNull CommandSender sender) {
		return sender;
	}

	@Override
	public void close() {
		// Paper keeps its senders.
	}
}
