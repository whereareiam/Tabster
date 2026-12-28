package me.whereareiam.tabster.platform.bukkit.common.player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.format.adventure.MinecraftLocales;
import me.whereareiam.tabster.adapter.command.CommandSource;
import net.kyori.adventure.audience.Audience;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Whoever runs a command on the server: a player, the console, or a command block.
 */
@RequiredArgsConstructor
public class BukkitSource implements CommandSource {
	/** Bukkit's own side of it. */
	@Getter
	private final @NotNull CommandSender sender;
	@Getter
	private final @NotNull Audience audience;

	@Override
	public @NotNull String name() {
		return sender.getName();
	}

	@Override
	public @NotNull Optional<UUID> uniqueId() {
		return player().map(Player::getUniqueId);
	}

	@Override
	public @NotNull Optional<Locale> clientLanguage() {
		return player().map(Player::getLocale).filter(language -> !language.isBlank()).map(MinecraftLocales::toLocale);
	}

	@Override
	public boolean isConsole() {
		return player().isEmpty();
	}

	private Optional<Player> player() {
		return sender instanceof Player player ? Optional.of(player) : Optional.empty();
	}
}
