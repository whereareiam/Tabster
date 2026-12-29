package me.whereareiam.tabster.common.group;

import me.whereareiam.configura.Configura;
import me.whereareiam.tabster.command.CommandReach;
import me.whereareiam.tabster.command.CommandWord;
import me.whereareiam.tabster.common.condition.ConditionReading;
import me.whereareiam.tabster.common.settings.ConfigFormat;
import me.whereareiam.tabster.common.settings.Installation;
import me.whereareiam.tabster.common.settings.ServerName;
import me.whereareiam.tabster.group.GroupHolder;
import me.whereareiam.tabster.group.exception.GroupException;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultGroupServiceTest {
	private static final GroupHolder NOBODY = new Someone("minecraft:overworld", "", Set.of());

	@TempDir
	Path folder;

	@Test
	void aNewInstallationHidesNothing() throws IOException {
		DefaultGroupService service = service("");

		assertEquals(List.of("default"), service.groups());
		assertTrue(read(service, NOBODY, "anything").allowsAll());
		// What the settings mean stands in the documentation, not in the file.
		assertFalse(Files.readString(folder.resolve("groups/default.yml")).contains("#"));
	}

	@Test
	void aGroupCountsWhereItsConditionsHold() throws IOException {
		write("any", """
				groups:
				  - id: everyone
				    commands: [msg]
				    requires: []
				  - id: builder
				    commands: [fly]
				    requires:
				      - permission: tabster.group.builder
				      - world: "*:overworld"
				""");
		DefaultGroupService service = service("");

		assertTrue(read(service, NOBODY, "msg").allows());
		assertFalse(read(service, NOBODY, "fly").leadsOn());
		assertTrue(read(service, new Someone("minecraft:overworld", "", Set.of("tabster.group.builder")), "fly").allows());
		assertFalse(read(service, new Someone("minecraft:the_end", "", Set.of("tabster.group.builder")), "fly").leadsOn());
		assertEquals(List.of("tabster.group.builder"), service.permissions());
	}

	@Test
	void filesShareTheirSetsAndConditions() throws IOException {
		write("servers", """
				groups:
				  - id: playable
				    includes: [teleport]
				    commands: [suicide]
				    requires:
				      - condition: playable
				    groups:
				      - id: playable-vip
				        commands: [near]
				        requires:
				          - condition: vip
				""");
		write("shared", """
				sets:
				  teleport:
				    includes: [homes]
				    commands: [spawn]
				  homes:
				    commands: [{regex: "homes?"}]
				    unlisted: [h]
				    blocked: [home delete]
				conditions:
				  playable:
				    - server: [survival-*, private-*]
				  vip:
				    - permission: tabster.group.vip
				""");
		GroupHolder player = new Someone("minecraft:overworld", "survival-test-1", Set.of());
		GroupHolder vip = new Someone("minecraft:overworld", "survival-test-1", Set.of("tabster.group.vip"));

		DefaultGroupService survival = service("survival-test-1");
		assertEquals(List.of("playable", "playable-vip"), survival.groups());
		for (String command : List.of("suicide", "spawn", "home", "homes")) assertTrue(read(survival, player, command).shows(), command);
		assertTrue(read(survival, player, "h").allows());
		assertFalse(read(survival, player, "h").shows());
		assertFalse(read(survival, player, "home delete").leadsOn());
		assertFalse(read(survival, player, "near").leadsOn());
		assertTrue(read(survival, vip, "near").allows());

		// The group inside does not count without the one around it.
		GroupHolder elsewhere = new Someone("minecraft:overworld", "lobby-1", Set.of("tabster.group.vip"));
		assertFalse(read(service("lobby-1"), elsewhere, "near").leadsOn());
	}

	@Test
	void aProxyTellsItsServersAndItselfApart() throws IOException {
		write("any", """
				groups:
				  - id: survival
				    commands: [home]
				    requires: [{server: survival-*}]
				  - id: europe
				    commands: [hub]
				    requires: [{proxy: eu-*}]
				""");
		GroupHolder player = new Someone("", "survival-1", Set.of());

		DefaultGroupService proxy = service("eu-1", Installation.PROXY);
		assertTrue(read(proxy, player, "home").allows());
		assertTrue(read(proxy, player, "hub").allows());
		assertFalse(read(proxy, new Someone("", "", Set.of()), "home").leadsOn());
		assertFalse(read(service("us-1", Installation.PROXY), player, "hub").leadsOn());

		// The same files on a server: it is no proxy, whatever its name.
		assertFalse(read(service("eu-1"), player, "hub").leadsOn());
	}

	@Test
	void aProxyWithoutANameIsNotAskedAbout() throws IOException {
		write("any", "groups: [{id: a, requires: [{server: survival-1}]}]");
		assertEquals(List.of("a"), service("", Installation.PROXY).groups());

		write("any", "groups: [{id: a, requires: [{proxy: eu-1}]}]");
		String message = assertThrows(GroupException.class, () -> service("", Installation.PROXY)).getMessage();
		assertTrue(message.contains("this proxy has no name yet"), message);
	}

	@Test
	void adminsCanBeSparedFromWhatIsBlocked() throws IOException {
		write("all", """
				conditions:
				  admin:
				    - permission: tabster.group.admin
				groups:
				  - id: everyone
				    commands: ["*"]
				    requires: []
				  - id: off
				    blocked: [stop]
				    requires:
				      - not:
				          - condition: admin
				""");
		DefaultGroupService service = service("");

		assertFalse(read(service, NOBODY, "stop").leadsOn());
		assertTrue(read(service, new Someone("minecraft:overworld", "", Set.of("tabster.group.admin")), "stop").allows());
	}

	@Test
	void anEmptyFolderAllowsNothing() throws IOException {
		Files.createDirectories(folder.resolve("groups"));

		assertFalse(read(service(""), NOBODY, "msg").leadsOn());
	}

	@Test
	void theSameGroupsReachAlike() throws IOException {
		write("any", "groups:\n  - {id: a, commands: [msg], requires: []}\n  - {id: b, commands: [fly], requires: [{world: a}]}\n");
		DefaultGroupService service = service("");

		assertEquals(service.reach(NOBODY), service.reach(new Someone("b", "", Set.of("anything"))));
		assertNotEquals(service.reach(NOBODY), service.reach(new Someone("a", "", Set.of())));
	}

	// A server may tick its players side by side, and asks about each where they tick.
	@Test
	void playersAskedAboutAtOnceGetTheirOwnGroups() throws IOException {
		write("any", """
				conditions:
				  builder:
				    - permission: tabster.group.builder
				groups:
				  - {id: everyone, commands: [msg], requires: []}
				  - {id: builder, commands: [fly], requires: [{condition: builder}, {world: "*:overworld"}]}
				""");
		DefaultGroupService service = service("");
		GroupHolder builder = new Someone("minecraft:overworld", "", Set.of("tabster.group.builder"));
		CommandReach builders = service.reach(builder);
		CommandReach nobodys = service.reach(NOBODY);
		assertNotEquals(builders, nobodys);

		assertTrue(IntStream.range(0, 20_000).parallel().allMatch(turn -> turn % 2 == 0
				? service.reach(builder).equals(builders)
				: service.reach(NOBODY).equals(nobodys)));
	}

	@Test
	void aConditionWithoutAnAnswerAllowsNothing() throws IOException {
		write("any", "groups:\n  - {id: a, commands: [msg], requires: []}\n  - {id: b, blocked: [msg], requires: [{permission: a.b}]}\n");

		assertFalse(read(service(""), new Unanswered(), "msg").leadsOn());
	}

	@Test
	void filesThatCannotBeUsedNameWhatIsWrong() throws IOException {
		refused("groups: [{id: a, exept: [stop], requires: []}]", "one.yml", "exept");
		refused("groups: [{id: a, commands: [msg]}]", "one.yml", "group a", "write []");
		refused("groups: [{id: a, commands: [msg], requires: }]", "group a", "write []");
		refused("groups: [{commands: [msg], requires: []}]", "one.yml", "no id");
		refused("groups: [{id: A b, requires: []}]", "A b");
		refused("groups: [{id: a, includes: [none], requires: []}]", "one.yml", "group a", "none");
		refused("groups: [{id: a, commands: ['/'], requires: []}]", "one.yml", "groups[0].commands[0]", "no word");
		refused("groups: [{id: a, commands: [{regex: 'a('}], requires: []}]", "one.yml", "regular expression");
		refused("groups: [{id: a, commands: [{regexp: 'a'}], requires: []}]", "one.yml", "regexp");
		refused("groups: [msg", "one.yml");
		refused("groups: [{id: a, requires: [{condition: vip}]}]", "one.yml", "vip");
		refused("groups: [{id: a, requires: [{premission: a.b}]}]", "one.yml", "premission");
		refused("groups: [{id: a, requires: [{chance: 50}]}]", "one.yml", "chance");
		refused("groups: [{id: a, requires: [{server: survival-1}]}]", "one.yml", "settings.yml");
		refused("conditions: {vip: [{premission: a.b}]}", "one.yml", "vip", "premission");
		refused("conditions: {vip: }", "one.yml", "vip", "write []");
		refused("sets: {a: {includes: [b]}, b: {includes: [a]}}", "one.yml", "includes itself");
		refused("sets: {a: {includes: [a]}}", "one.yml", "includes itself");
	}

	@Test
	void aNameStandsForOneThingAcrossTheFiles() throws IOException {
		write("one", "sets: {staff: {commands: [a]}}\nconditions: {staff: [{world: a}]}\ngroups: [{id: staff, requires: []}]\n");
		assertEquals(List.of("staff"), service("").groups());

		for (String second : List.of("sets: {staff: {}}", "conditions: {staff: []}", "groups: [{id: staff, requires: []}]")) {
			write("two", second);
			String message = assertThrows(GroupException.class, () -> service("")).getMessage();
			assertTrue(message.contains("one.yml") && message.contains("two.yml") && message.contains("staff"), message);
		}
	}

	@Test
	void aReloadThatFailsKeepsTheGroups() throws IOException {
		write("any", "groups: [{id: a, commands: [msg], requires: []}]");
		DefaultGroupService service = service("");

		write("any", "groups: [{id: a, commands: [help], requires: []}]");
		service.reload();
		assertTrue(read(service, NOBODY, "help").allows());

		write("any", "nonsense: true");
		assertThrows(GroupException.class, service::reload);
		assertTrue(read(service, NOBODY, "help").allows());
	}

	private void refused(String text, String... named) throws IOException {
		write("one", text);
		String message = assertThrows(GroupException.class, () -> service(""), text).getMessage();
		for (String part : named) assertTrue(message.contains(part), text + " is refused with: " + message);
	}

	private DefaultGroupService service(String name) {
		return service(name, Installation.SERVER);
	}

	private DefaultGroupService service(String name, Installation installation) {
		Configura configura = ConfigFormat.open(folder);
		ConditionReading conditions = new ConditionReading(configura, new ServerName("", name), installation);

		return new DefaultGroupService(new GroupFiles(configura, folder), conditions);
	}

	private void write(String file, String text) throws IOException {
		Files.createDirectories(folder.resolve("groups"));
		Files.writeString(folder.resolve("groups/" + file + ".yml"), text);
	}

	private static CommandReach read(DefaultGroupService service, GroupHolder holder, String words) {
		CommandReach reach = service.reach(holder);
		for (String word : words.split(" ")) reach = reach.then(CommandWord.of(word));

		return reach;
	}

	private record Someone(String in, String on, Set<String> permissions) implements GroupHolder {
		@Override
		public boolean hasPermission(@NotNull String permission) {
			return permissions.contains(permission);
		}

		@Override
		public @NotNull Optional<String> world() {
			return Optional.of(in).filter(name -> !name.isEmpty());
		}

		@Override
		public @NotNull Optional<String> server() {
			return Optional.of(on).filter(name -> !name.isEmpty());
		}
	}

	private static final class Unanswered implements GroupHolder {
		@Override
		public boolean hasPermission(@NotNull String permission) {
			throw new IllegalStateException("The permission mod is gone");
		}

		@Override
		public @NotNull Optional<String> world() {
			return Optional.empty();
		}

		@Override
		public @NotNull Optional<String> server() {
			return Optional.empty();
		}
	}
}
