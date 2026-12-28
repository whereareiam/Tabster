package me.whereareiam.tabster.platform.neoforge.player;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.tabster.adapter.command.definition.CommandsConfig;
import me.whereareiam.tabster.group.GroupPermissions;
import me.whereareiam.tabster.group.GroupService;
import me.whereareiam.tabster.group.model.CommandGroup;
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
 * The permissions of the groups and of {@code /tabster} at NeoForge, which the server's permission mod decides; without
 * one, operators have them. NeoForge takes permissions only while the server starts, so nobody has a group a reload adds
 * until the next start.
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
		Stream.concat(groups.groups().stream().map(CommandGroup::permission), commands.permissions().stream())
				.distinct()
				.forEach(permission -> nodes.put(permission, node(permission)));

		nodes.values().forEach(event::addNodes);
	}

	/**
	 * Tells whether a player was given a group.
	 *
	 * @param player the player
	 * @param group  the group
	 * @return whether they have its permission
	 */
	public boolean has(@NotNull ServerPlayer player, @NotNull CommandGroup group) {
		PermissionNode<Boolean> node = nodes.get(group.permission());

		return node != null && PermissionAPI.getPermission(player, node);
	}

	@Override
	public @NotNull List<String> awaitingRestart() {
		return groups.groups().stream()
				.filter(group -> !group.everyone() && !nodes.containsKey(group.permission()))
				.map(CommandGroup::id)
				.toList();
	}

	// NeoForge writes a permission as an owner and a name, joined by a dot.
	private static PermissionNode<Boolean> node(String permission) {
		String[] parts = permission.split("\\.", 2);
		if (parts.length < 2) throw new IllegalStateException("commands.yml: the permission " + permission + " has no dot");

		return new PermissionNode<>(parts[0], parts[1], PermissionTypes.BOOLEAN,
				(player, uniqueId, context) -> player != null && player.hasPermissions(Commands.LEVEL_GAMEMASTERS));
	}
}
