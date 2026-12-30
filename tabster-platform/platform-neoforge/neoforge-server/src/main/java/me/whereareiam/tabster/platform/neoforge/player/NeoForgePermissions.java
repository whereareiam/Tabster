package me.whereareiam.tabster.platform.neoforge.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.command.definition.CommandsConfig;
import me.whereareiam.tabster.group.GroupPermissions;
import me.whereareiam.tabster.group.GroupService;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * The permissions the groups' conditions ask about and those of {@code /tabster} at NeoForge, which the server's permission
 * mod decides; without one, operators have them. NeoForge takes permissions only while the server starts, so nobody has one
 * a reload adds until the next start.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class NeoForgePermissions implements GroupPermissions {
	private final GroupService groups;
	private final CommandsConfig commands;

	private final Map<String, PermissionNode<Boolean>> nodes = new ConcurrentHashMap<>();

	/**
	 * Registers every permission.
	 *
	 * @param event NeoForge's call for permissions
	 */
	public void gather(@NotNull PermissionGatherEvent.Nodes event) {
		Stream.concat(groups.permissions().stream(), commands.permissions().stream())
				.distinct()
				.forEach(permission -> nodes.put(permission, node(permission)));

		nodes.values().forEach(event::addNodes);
	}

	/**
	 * Tells whether a player has a permission.
	 *
	 * @param player     the player
	 * @param permission one that was registered as the server started
	 * @return whether they have it
	 */
	public boolean has(@NotNull ServerPlayer player, @NotNull String permission) {
		PermissionNode<Boolean> node = nodes.get(permission);

		return node != null && PermissionAPI.getPermission(player, node);
	}

	@Override
	public @NotNull List<String> awaitingRestart() {
		return groups.permissions().stream().filter(permission -> !nodes.containsKey(permission)).toList();
	}

	// NeoForge writes a permission as an owner and a name, joined by a dot.
	private static PermissionNode<Boolean> node(String permission) {
		String[] parts = permission.split("\\.", 2);
		if (parts.length < 2) throw new IllegalStateException("The permission " + permission + " in Tabster's files has no dot");

		return new PermissionNode<>(parts[0], parts[1], PermissionTypes.BOOLEAN,
				(player, uniqueId, context) -> player != null && player.hasPermissions(Commands.LEVEL_GAMEMASTERS));
	}
}
