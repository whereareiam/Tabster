package me.whereareiam.tabster.adapter.packetevents;

import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What each client asked the server to complete, since the answer only names the question.
 */
final class CompletionRequests {
	// A client asks at each key, and wants only the last answer: older questions are forgotten rather than piled up.
	private static final int LATEST = 32;

	private final Map<UUID, Map<Integer, String>> requests = new ConcurrentHashMap<>();

	void add(@NotNull UUID player, int id, @NotNull String typed) {
		requests.compute(player, (key, known) -> {
			Map<Integer, String> asked = known == null ? new LinkedHashMap<>() : known;
			asked.put(id, typed);
			if (asked.size() > LATEST) asked.remove(asked.keySet().iterator().next());

			return asked;
		});
	}

	@NotNull Optional<String> take(@NotNull UUID player, int id) {
		String[] typed = new String[1];
		requests.computeIfPresent(player, (key, asked) -> {
			typed[0] = asked.remove(id);

			return asked;
		});

		return Optional.ofNullable(typed[0]);
	}

	void forget(@NotNull UUID player) {
		requests.remove(player);
	}
}
