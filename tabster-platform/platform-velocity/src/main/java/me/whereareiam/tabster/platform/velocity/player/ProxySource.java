package me.whereareiam.tabster.platform.velocity.player;

import com.velocitypowered.api.proxy.Player;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.command.CommandSource;
import net.kyori.adventure.audience.Audience;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Whoever runs a command on the proxy: a player or the console.
 */
@RequiredArgsConstructor
public final class ProxySource implements CommandSource {
	/** Velocity's own side of it. */
	@Getter
	private final @NotNull com.velocitypowered.api.command.CommandSource sender;

	@Override
	public @NotNull String name() {
		return player().map(Player::getUsername).orElse("CONSOLE");
	}

	@Override
	public @NotNull Optional<UUID> uniqueId() {
		return player().map(Player::getUniqueId);
	}

	@Override
	public @NotNull Optional<Locale> clientLanguage() {
		return player().map(Player::getEffectiveLocale);
	}

	@Override
	public @NotNull Audience audience() {
		return sender;
	}

	@Override
	public boolean isConsole() {
		return player().isEmpty();
	}

	private Optional<Player> player() {
		return sender instanceof Player player ? Optional.of(player) : Optional.empty();
	}
}
