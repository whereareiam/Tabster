package me.whereareiam.tabster.common.group;

import me.whereareiam.configura.Configura;
import me.whereareiam.configura.merge.MergeBehavior;
import me.whereareiam.configura.type.Format;
import me.whereareiam.configura.type.UnknownFieldPolicy;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.exception.GroupException;
import me.whereareiam.tabster.group.model.CommandGroup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultGroupServiceTest {
	private static final GroupHolder NOBODY = group -> false;

	private final Configura configura = Configura.builder()
			.format(Format.YAML)
			.mergeBehavior(MergeBehavior.builder().unknownFields(UnknownFieldPolicy.REJECT).build())
			.build();

	@TempDir
	Path folder;

	@Test
	void aNewInstallationHidesNothing() {
		DefaultGroupService service = service();

		assertEquals(List.of("everyone"), ids(service));
		assertTrue(service.reach(NOBODY).then("anything").allowsAll());
		assertTrue(Files.exists(folder.resolve("groups/everyone.yml")));
	}

	@Test
	void aGroupIsForThoseWhoHoldIt() throws IOException {
		write("everyone", "everyone: true\ncommands: [msg]\n");
		write("builder", "commands: [fly]\n");
		DefaultGroupService service = service();

		assertTrue(service.reach(NOBODY).then("msg").allows());
		assertFalse(service.reach(NOBODY).then("fly").leadsOn());
		assertTrue(service.reach(group -> group.permission().equals("tabster.group.builder")).then("fly").allows());
	}

	@Test
	void whoeverHasAGroupHasTheOnesItIncludes() throws IOException {
		write("helper", "commands: [mute]\n");
		write("moderator", "includes: [helper]\ncommands: [ban]\n");
		write("admin", "includes: [moderator, admin]\n");
		DefaultGroupService service = service();

		assertTrue(service.reach(group -> group.id().equals("admin")).then("mute").allows());
		assertFalse(service.reach(group -> group.id().equals("helper")).then("ban").leadsOn());
	}

	@Test
	void anEmptyFolderAllowsNothing() throws IOException {
		Files.createDirectories(folder.resolve("groups"));

		assertFalse(service().reach(NOBODY).then("msg").leadsOn());
	}

	@Test
	void filesThatCannotBeUsedNameWhatIsWrong() throws IOException {
		write("everyone", "everyone: true\nexept: [stop]\n");
		assertTrue(assertThrows(GroupException.class, this::service).getMessage().contains("exept"));

		write("everyone", "includes: [nobody]\n");
		assertTrue(assertThrows(GroupException.class, this::service).getMessage().contains("nobody"));

		write("everyone", "commands: ['/']\n");
		assertTrue(assertThrows(GroupException.class, this::service).getMessage().contains("empty command"));

		write("everyone", "commands: [msg\n");
		assertTrue(assertThrows(GroupException.class, this::service).getMessage().contains("everyone.yml"));

		Files.delete(folder.resolve("groups/everyone.yml"));
		write("Every One", "commands: [msg]\n");
		assertTrue(assertThrows(GroupException.class, this::service).getMessage().contains("Every One.yml"));
	}

	@Test
	void aReloadThatFailsKeepsTheGroups() throws IOException {
		write("everyone", "everyone: true\ncommands: [msg]\n");
		DefaultGroupService service = service();

		write("everyone", "everyone: true\ncommands: [help]\n");
		service.reload();
		assertTrue(service.reach(NOBODY).then("help").allows());

		write("everyone", "nonsense: true\n");
		assertThrows(GroupException.class, service::reload);
		assertTrue(service.reach(NOBODY).then("help").allows());
	}

	private DefaultGroupService service() {
		return new DefaultGroupService(new GroupFiles(configura, folder));
	}

	private void write(String group, String text) throws IOException {
		Files.createDirectories(folder.resolve("groups"));
		Files.writeString(folder.resolve("groups/" + group + ".yml"), text);
	}

	private static List<String> ids(DefaultGroupService service) {
		return service.groups().stream().map(CommandGroup::id).toList();
	}
}
