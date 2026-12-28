package me.whereareiam.tabster.testing;

import me.whereareiam.anvil.api.player.SimulatedPlayer;
import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.anvil.capability.commands.Commands;
import me.whereareiam.anvil.capability.dispatch.Dispatch;
import me.whereareiam.anvil.capability.messages.MessageWatch;
import me.whereareiam.anvil.capability.messages.Messages;
import me.whereareiam.anvil.capability.session.Session;
import me.whereareiam.anvil.integration.junit.AnvilTest;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A player sees and runs the commands their groups list and no others, an operator keeps all of them, and a reload or
 * another world changes both while everyone stays online.
 */
final class FilterJourneyTest {
	private static final Duration ANSWER = Duration.ofSeconds(10);

	@Test
	@AnvilTest(FilterScenario.class)
	void playersSeeAndRunOnlyWhatTheirGroupsList(ScenarioContext anvil) throws Exception {
		Dispatch console = anvil.processes().server("server").capability(Dispatch.class);
		SimulatedPlayer player = join(anvil, "Lena");
		SimulatedPlayer operator = join(anvil, "Keeper");
		console.execute("op Keeper");

		seesOnlyItsOwn(player, operator);
		isRefusedAlike(player);
		usesWhatIsUnlisted(player);
		aValueIsBlockedAlone(operator);
		anotherWorldChangesTheCommands(player, console);
		theConsoleIsNotFiltered(player, console);
		theHiddenCommandsAreListed(operator);
		aReloadReachesWhoIsOnline(anvil, player, operator);
		theStatisticsNameNobody();
	}

	private static void seesOnlyItsOwn(SimulatedPlayer player, SimulatedPlayer operator) {
		player.capability(Commands.class).tree(tree -> tree.literal("me").isPresent() && tree.literal("list").isEmpty(), ANSWER);
		operator.capability(Commands.class)
				.tree(tree -> tree.literal("gamemode").isPresent() && tree.literal("tabster").isPresent(), ANSWER);
	}

	private static void isRefusedAlike(SimulatedPlayer player) throws InterruptedException {
		told(player, "me waves", "waves");
		told(player, "msg Keeper hello", "no command called /msg Keeper hello");
		told(player, "nonsense", "no command called /nonsense");
		told(player, "gamemode creative", "no command called /gamemode creative");
	}

	private static void usesWhatIsUnlisted(SimulatedPlayer player) throws InterruptedException {
		told(player, "list", "commands.list.players");
	}

	private static void aValueIsBlockedAlone(SimulatedPlayer operator) throws InterruptedException {
		told(operator, "gamemode creative", "no command called /gamemode creative");
		told(operator, "gamemode adventure", "commands.gamemode.success.self");
	}

	// Nobody but the player's world decides about /random, and nobody tells Tabster that it changed.
	private static void anotherWorldChangesTheCommands(SimulatedPlayer player, Dispatch console) throws InterruptedException {
		told(player, "random value 5..5", "no command called /random");
		console.execute("execute in minecraft:the_nether run tp Lena 0 100 0");
		player.capability(Commands.class).tree(tree -> tree.literal("random").isPresent(), ANSWER);
		told(player, "random value 5..5", "commands.random");

		console.execute("execute in minecraft:overworld run tp Lena 0 0 0");
		player.capability(Commands.class).tree(tree -> tree.literal("random").isEmpty(), ANSWER);
	}

	// /msg is hidden from Lena, and still works where the server runs it as her.
	private static void theConsoleIsNotFiltered(SimulatedPlayer player, Dispatch console) throws InterruptedException {
		MessageWatch chat = player.capability(Messages.class).watch();
		console.execute("execute as Lena run msg Lena from the console");

		chat.received(text -> text.contains("from the console"), ANSWER);
	}

	private static void theHiddenCommandsAreListed(SimulatedPlayer operator) throws InterruptedException {
		String hidden = told(operator, "tabster hidden Lena", "Hidden from Lena");
		assertTrue(hidden.contains("/msg"), hidden);
		assertFalse(hidden.contains("/me,"), hidden);

		told(operator, "tabster hidden Keeper", "nothing hidden from Keeper");
		told(operator, "tabster hidden Nobody", "The player Nobody is not online");
	}

	private static void aReloadReachesWhoIsOnline(ScenarioContext anvil, SimulatedPlayer player, SimulatedPlayer operator)
			throws Exception {
		write(anvil, "everyone", "groups: [{id: everyone, commands: [msg], requires: []}]");
		write(anvil, "builder", "groups: [{id: builder, commands: [fill], requires: [{permission: tabster.group.builder}]}]");
		MessageWatch answers = operator.capability(Messages.class).watch();
		told(operator, "tabster reload", "There are 3 groups now");
		answers.received(text -> text.contains("before a restart") && text.contains("tabster.group.builder"), ANSWER);
		player.capability(Commands.class).tree(tree -> tree.literal("msg").isPresent() && tree.literal("me").isEmpty(), ANSWER);

		write(anvil, "everyone", "groups: [{id: everyone, comands: [msg], requires: []}]");
		told(operator, "tabster reload", "comands");
		told(player, "me waves", "no command called /me waves");
		told(player, "msg Keeper hello", "hello");
	}

	private static void theStatisticsNameNobody() throws InterruptedException {
		String metrics = StatisticsReceiver.metrics();
		assertTrue(metrics.contains("\"plugin_type\":\"NEOFORGE\""), metrics);
		assertTrue(metrics.contains("\"commands_refused\""), metrics);

		for (String secret : new String[]{"Lena", "Keeper", "nonsense", "gamemode", "builder", "staff", "nether", "survival"})
			assertFalse(metrics.contains(secret), secret + " left the server: " + metrics);
	}

	private static SimulatedPlayer join(ScenarioContext anvil, String name) {
		SimulatedPlayer player = anvil.players().create(name);
		Session session = player.capability(Session.class);
		session.connect();
		session.connected();

		return player;
	}

	private static String told(SimulatedPlayer player, String command, String expected) throws InterruptedException {
		Messages messages = player.capability(Messages.class);
		MessageWatch watch = messages.watch();
		messages.command(command);

		return watch.received(text -> text.contains(expected), ANSWER).plain();
	}

	private static void write(ScenarioContext anvil, String group, String text) throws IOException {
		Path server = Path.of(anvil.processes().server("server").files().location());
		Files.writeString(server.resolve(FilterScenario.GROUPS).resolve(group + ".yml"), text);
	}
}
