package me.whereareiam.tabster.platform.neoforge.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.mojang.brigadier.tree.CommandNode;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.brigadier.HiddenCommands;
import me.whereareiam.tabster.command.PlayerCommands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * The commands of the players on the running server.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class NeoForgePlayerCommands implements PlayerCommands {
	private final PlayerFilter filter;

	@Override
	public void refresh() {
		MinecraftServer server = server();
		server.getPlayerList().getPlayers().forEach(server.getCommands()::sendCommands);
	}

	@Override
	public @NotNull Optional<List<String>> hiddenFrom(@NotNull String player) {
		MinecraftServer server = server();

		return Optional.ofNullable(server.getPlayerList().getPlayerByName(player)).map(found -> HiddenCommands.of(
				server.getCommands().getDispatcher().getRoot(), usable(found.createCommandSourceStack()), filter.reach(found)));
	}

	@Override
	public @NotNull List<String> online() {
		return server().getPlayerList().getPlayers().stream().map(ServerPlayer::getScoreboardName).toList();
	}

	private static Predicate<CommandNode<CommandSourceStack>> usable(CommandSourceStack source) {
		return node -> node.canUse(source);
	}

	// Asked only by a command, which only a running server runs.
	private static MinecraftServer server() {
		return ServerLifecycleHooks.getCurrentServer();
	}
}
