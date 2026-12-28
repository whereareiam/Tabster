package me.whereareiam.tabster.testing;

import me.whereareiam.anvil.api.process.ConsoleWatch;
import me.whereareiam.anvil.api.process.ProcessConsole;
import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.anvil.capability.dispatch.Dispatch;
import me.whereareiam.anvil.capability.messages.MessageWatch;
import me.whereareiam.anvil.integration.junit.AnvilTest;
import me.whereareiam.tabster.testing.scenario.FilterScenario;
import me.whereareiam.tabster.testing.scenario.Platform;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A player sees and runs the commands their groups list and no others, an operator keeps all of them, and a reload or
 * another world changes both while everyone stays online. Every server Tabster runs on behaves the same.
 */
final class FilterJourneyTest {
	@Test
	@AnvilTest(FilterScenario.NeoForge.class)
	void onNeoForge(ScenarioContext anvil) throws Exception {
		playersSeeAndRunOnlyWhatTheirGroupsList(anvil, Platform.NEOFORGE);
	}

	@Test
	@AnvilTest(FilterScenario.OldestPaper.class)
	void theOldestPaperStarts(ScenarioContext anvil) throws Exception {
		ProcessConsole console = anvil.processes().server("server").console();
		ConsoleWatch answers = console.watch();
		console.sendCommand("tabster reload");

		answers.printed("groups now, and every player has", Duration.ofSeconds(10));
		new JourneyFiles(anvil, "server", Platform.PAPER).aBadFileStopsTheStart();
	}

	@Test
	@AnvilTest(FilterScenario.EarlyPaper.class)
	void onAnEarlyPaper(ScenarioContext anvil) throws Exception {
		playersSeeAndRunOnlyWhatTheirGroupsList(anvil, Platform.PAPER);
	}

	@Test
	@AnvilTest(FilterScenario.NewestPaper.class)
	void onTheNewestPaper(ScenarioContext anvil) throws Exception {
		playersSeeAndRunOnlyWhatTheirGroupsList(anvil, Platform.PAPER);
	}

	@Test
	@AnvilTest(FilterScenario.PaperWithPacketEvents.class)
	void onPaperWithPacketEvents(ScenarioContext anvil) throws Exception {
		playersSeeAndRunOnlyWhatTheirGroupsList(anvil, Platform.PAPER);
	}

	@Test
	@AnvilTest(FilterScenario.OldestSpigot.class)
	void onTheOldestSpigot(ScenarioContext anvil) throws Exception {
		playersSeeAndRunOnlyWhatTheirGroupsList(anvil, Platform.SPIGOT);
	}

	@Test
	@AnvilTest(FilterScenario.NewestSpigot.class)
	void onTheNewestSpigot(ScenarioContext anvil) throws Exception {
		playersSeeAndRunOnlyWhatTheirGroupsList(anvil, Platform.SPIGOT);
	}

	private static void playersSeeAndRunOnlyWhatTheirGroupsList(ScenarioContext anvil, Platform platform) throws Exception {
		Dispatch console = anvil.processes().server("server").capability(Dispatch.class);
		JourneyFiles files = new JourneyFiles(anvil, "server", platform);
		JourneyPlayer player = JourneyPlayer.join(anvil, "Lena");
		JourneyPlayer operator = JourneyPlayer.join(anvil, "Keeper");
		console.execute("op Keeper");

		player.sees(List.of("me", "help"), List.of("list", "msg", "gamemode", "tabster"));
		operator.sees(List.of("gamemode", "tabster"), List.of());
		isRefusedAlike(player);
		player.told("list", "commands.list.players");
		aValueIsBlockedAlone(operator);

		anotherWorldChangesTheCommands(player, console);
		theConsoleIsNotFiltered(player, console);
		theHiddenCommandsAreListed(operator);
		aReloadReachesWhoIsOnline(files, player, operator);
		if (platform == Platform.NEOFORGE) aNewPermissionNeedsARestart(files, operator);

		theStatisticsNameNobody(anvil, platform);
		files.aBadFileStopsTheStart();
	}

	private static void isRefusedAlike(JourneyPlayer player) throws InterruptedException {
		player.told("me waves", "waves");
		player.refused("msg Keeper hello");
		player.refused("minecraft:msg Keeper hello");
		player.refused("nonsense");
		player.refused("gamemode creative");
	}

	private static void aValueIsBlockedAlone(JourneyPlayer operator) throws InterruptedException {
		operator.refused("gamemode creative");
		operator.refused("minecraft:gamemode creative");
		operator.told("gamemode adventure", "commands.gamemode.success.self");
	}

	// Nobody but the player's world decides about /random, and nobody tells Tabster that it changed.
	private static void anotherWorldChangesTheCommands(JourneyPlayer player, Dispatch console) throws InterruptedException {
		player.refused("random value 5..5");
		console.execute("execute in minecraft:the_nether run tp Lena 0 100 0");
		player.sees(List.of("random"), List.of());
		player.told("random value 5..5", "commands.random");

		console.execute("execute in minecraft:overworld run tp Lena 0 0 0");
		player.sees(List.of(), List.of("random"));
	}

	// /msg is hidden from Lena, and still works where the server runs it as her.
	private static void theConsoleIsNotFiltered(JourneyPlayer player, Dispatch console) throws InterruptedException {
		MessageWatch chat = player.watch();
		console.execute("execute as Lena run msg Lena from the console");

		JourneyPlayer.received(chat, "from the console");
	}

	private static void theHiddenCommandsAreListed(JourneyPlayer operator) throws InterruptedException {
		String hidden = operator.told("tabster hidden Lena", "Hidden from Lena");
		assertTrue(hidden.contains("/msg"), hidden);
		assertFalse(hidden.contains("/me,"), hidden);

		operator.told("tabster hidden Keeper", "nothing hidden from Keeper");
		operator.told("tabster hidden Nobody", "The player Nobody is not online");
	}

	private static void aReloadReachesWhoIsOnline(JourneyFiles files, JourneyPlayer player, JourneyPlayer operator)
			throws Exception {
		files.write("everyone", "groups: [{id: everyone, commands: [msg], requires: []}]");
		operator.told("tabster reload", "There are 2 groups now");
		player.sees(List.of("msg"), List.of("me"));

		files.write("everyone", "groups: [{id: everyone, comands: [msg], requires: []}]");
		operator.told("tabster reload", "comands");
		player.refused("me waves");
		player.told("msg Keeper hello", "hello");

		files.write("everyone", "groups: [{id: everyone, commands: [msg], requires: []}]");
	}

	// NeoForge takes permissions only as a server starts.
	private static void aNewPermissionNeedsARestart(JourneyFiles files, JourneyPlayer operator) throws Exception {
		files.write("builder", "groups: [{id: builder, commands: [fill], requires: [{permission: tabster.group.builder}]}]");
		MessageWatch answers = operator.watch();
		operator.told("tabster reload", "There are 3 groups now");

		String warning = JourneyPlayer.received(answers, "before a restart");
		assertTrue(warning.contains("tabster.group.builder"), warning);
	}

	private static void theStatisticsNameNobody(ScenarioContext anvil, Platform platform) throws InterruptedException {
		String metrics = StatisticsReceiver.of(anvil.definition().name()).metrics();
		assertTrue(metrics.contains("\"plugin_type\":\"" + platform + "\""), metrics);
		assertTrue(metrics.contains("\"commands_refused\""), metrics);

		for (String secret : List.of("Lena", "Keeper", "nonsense", "gamemode", "builder", "staff", "nether", "survival"))
			assertFalse(metrics.contains(secret), secret + " left the server: " + metrics);
	}
}
