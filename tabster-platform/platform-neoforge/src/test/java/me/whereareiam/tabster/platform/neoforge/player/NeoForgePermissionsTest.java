package me.whereareiam.tabster.platform.neoforge.player;

import me.whereareiam.tabster.adapter.command.definition.CommandsConfig;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.GroupService;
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
	void whatGroupsAskAboutAndEveryCommandIsRegistered() {
		groups.asked.add("tabster.group.staff");
		PermissionGatherEvent.Nodes event = new PermissionGatherEvent.Nodes();
		permissions.gather(event);

		assertEquals(Set.of("tabster.group.staff", "tabster.command.reload", "tabster.command.hidden"),
				event.getNodes().stream().map(PermissionNode::getNodeName).collect(Collectors.toSet()));
	}

	@Test
	void aPermissionThatIsNewSinceTheStartAwaitsTheNext() {
		groups.asked.add("tabster.group.staff");
		permissions.gather(new PermissionGatherEvent.Nodes());
		assertEquals(List.of(), permissions.awaitingRestart());

		groups.asked.add("tabster.group.builder");
		assertEquals(List.of("tabster.group.builder"), permissions.awaitingRestart());
	}

	private static final class Groups implements GroupService {
		private final List<String> asked = new ArrayList<>();

		@Override
		public @NotNull List<String> groups() {
			throw new UnsupportedOperationException("The permissions do not ask which groups there are");
		}

		@Override
		public @NotNull List<String> permissions() {
			return asked;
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
