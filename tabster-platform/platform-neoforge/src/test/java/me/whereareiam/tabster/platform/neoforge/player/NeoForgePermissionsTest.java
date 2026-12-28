package me.whereareiam.tabster.platform.neoforge.player;

import me.whereareiam.tabster.adapter.command.definition.CommandsConfig;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.GroupService;
import me.whereareiam.tabster.group.model.CommandGroup;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NeoForgePermissionsTest {
	private final Groups groups = new Groups();
	private final NeoForgePermissions permissions = new NeoForgePermissions(groups, new CommandsConfig());

	@Test
	void everyGroupAndCommandHasAPermission() {
		groups.add("staff", false);
		PermissionGatherEvent.Nodes event = new PermissionGatherEvent.Nodes();
		permissions.gather(event);

		assertEquals(Set.of("tabster.group.staff", "tabster.command.reload", "tabster.command.hidden"),
				event.getNodes().stream().map(PermissionNode::getNodeName).collect(Collectors.toSet()));
	}

	@Test
	void aGroupThatIsNewSinceTheStartAwaitsTheNext() {
		groups.add("staff", false);
		permissions.gather(new PermissionGatherEvent.Nodes());
		assertEquals(List.of(), permissions.awaitingRestart());

		groups.add("builder", false);
		groups.add("everyone", true);
		assertEquals(List.of("builder"), permissions.awaitingRestart());
	}

	private static final class Groups implements GroupService {
		private final List<CommandGroup> groups = new ArrayList<>();

		private void add(String id, boolean everyone) {
			groups.add(CommandGroup.builder().id(id).everyone(everyone).build());
		}

		@Override
		public @NotNull List<CommandGroup> groups() {
			return groups;
		}

		@Override
		public @NotNull CommandReach reach(@NotNull GroupHolder holder) {
			throw new UnsupportedOperationException("The permissions do not ask how far a group reaches");
		}

		@Override
		public void reload() {
			throw new UnsupportedOperationException("The permissions do not reload the groups");
		}
	}
}
