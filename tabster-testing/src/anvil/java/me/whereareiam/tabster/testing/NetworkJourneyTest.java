package me.whereareiam.tabster.testing;

import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.anvil.capability.dispatch.Dispatch;
import me.whereareiam.anvil.capability.messages.MessageWatch;
import me.whereareiam.anvil.integration.junit.AnvilTest;
import me.whereareiam.tabster.testing.scenario.NetworkScenario;
import me.whereareiam.tabster.testing.scenario.Platform;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tabster on a proxy alone filters the proxy's commands and, unless its settings say otherwise, those of the servers
 * behind it, by the server and world a player is in.
 */
final class NetworkJourneyTest {
	@Test
	@AnvilTest(NetworkScenario.Everything.class)
	void theProxyFiltersTheWholeNetwork(ScenarioContext anvil) throws Exception {
		Dispatch survival = anvil.processes().server("survival-1").capability(Dispatch.class);
		JourneyFiles files = new JourneyFiles(anvil, "proxy", Platform.VELOCITY);
		JourneyPlayer player = JourneyPlayer.join(anvil, "Lena");

		player.sees(List.of("me", "server"), List.of("list", "msg", "random", "teammsg", "tabster"));
		player.told("me waves", "waves");
		player.told("list", "commands.list.players");
		for (String hidden : List.of("nonsense", "msg Lena hello", "teammsg hello", "random value 5..5")) player.refused(hidden);

		anotherWorldChangesTheCommands(player, survival);
		theConsoleIsNotFiltered(player, survival);
		anotherServerChangesTheCommands(player);
		aReloadReachesWhoIsOnline(anvil, files, player);
		theStatisticsNameNobody(anvil);
		files.aBadFileStopsTheStart();
	}

	@Test
	@AnvilTest(NetworkScenario.OwnCommands.class)
	void theProxyFiltersOnlyItsOwnCommands(ScenarioContext anvil) throws Exception {
		JourneyPlayer player = JourneyPlayer.join(anvil, "Lena");

		player.sees(List.of("me", "msg", "list"), List.of("server"));
		player.told("msg Lena hello", "hello");
		// The server answers for a hidden command as for one nobody has.
		player.told("server", "command.unknown.command");
		player.told("nonsense", "command.unknown.command");
	}

	private static void anotherWorldChangesTheCommands(JourneyPlayer player, Dispatch survival) throws InterruptedException {
		survival.execute("execute in minecraft:the_nether run tp Lena 0 100 0");
		player.sees(List.of("random"), List.of());
		player.told("random value 5..5", "commands.random");

		survival.execute("execute in minecraft:overworld run tp Lena 0 0 0");
		player.sees(List.of(), List.of("random"));
	}

	private static void theConsoleIsNotFiltered(JourneyPlayer player, Dispatch survival) throws InterruptedException {
		MessageWatch chat = player.watch();
		survival.execute("execute as Lena run msg Lena from the console");

		JourneyPlayer.received(chat, "from the console");
	}

	private static void anotherServerChangesTheCommands(JourneyPlayer player) throws InterruptedException {
		player.sends("server private-1");
		player.sees(List.of("me", "msg", "server"), List.of("random"));
		player.told("msg Lena hello", "hello");
	}

	private static void aReloadReachesWhoIsOnline(ScenarioContext anvil, JourneyFiles files, JourneyPlayer player)
			throws Exception {
		Dispatch console = anvil.processes().proxy("proxy").capability(Dispatch.class);
		files.write("everyone", "groups: [{id: everyone, commands: [help], requires: []}]");
		console.execute("tabster reload");
		player.sees(List.of("help"), List.of("me", "server"));

		files.write("everyone", "groups: [{id: everyone, comands: [me], requires: []}]");
		console.execute("tabster reload");
		player.refused("me waves");
	}

	private static void theStatisticsNameNobody(ScenarioContext anvil) throws InterruptedException {
		String metrics = StatisticsReceiver.of(anvil.definition().name()).metrics();
		assertTrue(metrics.contains("\"plugin_type\":\"VELOCITY\""), metrics);

		for (String secret : List.of("Lena", "nonsense", "eu-1", "private", "survival"))
			assertFalse(metrics.contains(secret), secret + " left the proxy: " + metrics);
	}
}
