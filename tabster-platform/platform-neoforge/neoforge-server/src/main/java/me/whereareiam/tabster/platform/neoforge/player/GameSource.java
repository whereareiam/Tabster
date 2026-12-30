package me.whereareiam.tabster.platform.neoforge.player;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.format.adventure.MinecraftLocales;
import me.whereareiam.tabster.adapter.command.CommandSource;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Whoever runs a command on the server: a player, the console, or a block or function.
 */
@RequiredArgsConstructor
public final class GameSource implements CommandSource {
	/** The game's own side of it. */
	@Getter
	private final @NotNull CommandSourceStack stack;

	@Override
	public @NotNull String name() {
		return stack.getTextName();
	}

	@Override
	public @NotNull Optional<UUID> uniqueId() {
		return player().map(Entity::getUUID);
	}

	@Override
	public @NotNull Optional<Locale> clientLanguage() {
		return player()
				.map(player -> MinecraftLocales.toLocale(player.clientInformation().language()))
				.filter(language -> !language.equals(Locale.ROOT));
	}

	@Override
	public @NotNull Audience audience() {
		MinecraftServerAudiences audiences = MinecraftServerAudiences.of(stack.getServer());

		return player().map(audiences::audience).orElseGet(() -> audiences.audience(stack));
	}

	@Override
	public boolean isConsole() {
		return player().isEmpty();
	}

	private Optional<ServerPlayer> player() {
		return Optional.ofNullable(stack.getPlayer());
	}
}
