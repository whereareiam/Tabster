package me.whereareiam.tabster.testing;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.anvil.api.player.SimulatedPlayer;
import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.anvil.capability.commands.Commands;
import me.whereareiam.anvil.capability.messages.MessageWatch;
import me.whereareiam.anvil.capability.messages.Messages;
import me.whereareiam.anvil.capability.session.Session;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;

/**
 * A player of a journey: the commands their client knows, and what they are told when they send one.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class JourneyPlayer {
	private static final Duration ANSWER = Duration.ofSeconds(10);

	private final SimulatedPlayer player;

	static @NotNull JourneyPlayer join(@NotNull ScenarioContext anvil, @NotNull String name) {
		SimulatedPlayer player = anvil.players().create(name);
		Session session = player.capability(Session.class);
		session.connect();
		session.connected();

		return new JourneyPlayer(player);
	}

	/** Waits until the client knows some commands and not others. */
	void sees(@NotNull List<String> shown, @NotNull List<String> hidden) {
		player.capability(Commands.class).tree(tree -> shown.stream().allMatch(name -> tree.literal(name).isPresent())
				&& hidden.stream().allMatch(name -> tree.literal(name).isEmpty()), ANSWER);
	}

	/** Sends a command whose effect shows elsewhere. */
	void sends(@NotNull String command) {
		player.capability(Messages.class).command(command);
	}

	/** Sends a command and waits for a message that contains a text. */
	@NotNull String told(@NotNull String command, @NotNull String expected) throws InterruptedException {
		MessageWatch watch = watch();
		sends(command);

		return received(watch, expected);
	}

	/** Sends a command that has to be answered as one that does not exist. */
	void refused(@NotNull String command) throws InterruptedException {
		told(command, "no command called /" + command);
	}

	@NotNull MessageWatch watch() {
		return player.capability(Messages.class).watch();
	}

	static @NotNull String received(@NotNull MessageWatch watch, @NotNull String expected) throws InterruptedException {
		return watch.received(text -> text.contains(expected), ANSWER).plain();
	}
}
