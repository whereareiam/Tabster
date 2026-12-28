package me.whereareiam.tabster.testing;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

/**
 * Stands for FastStats, so a journey sees exactly what would leave a server and nothing reaches the real one.
 */
public final class StatisticsReceiver {
	/** FastStats' settings with everything on, which it otherwise only writes on a server's first start. */
	public static final @NotNull String CONFIG = """
			enabled=true
			submitMetrics=true
			submitAdditionalMetrics=true
			submitErrors=true
			serverId=7f1c2f0e-5a6b-4d1e-9c55-0d8f3f1f6a11
			debug=false
			configVersion=3
			""";

	private static final Map<String, StatisticsReceiver> OF_SCENARIOS = new ConcurrentHashMap<>();

	private final BlockingQueue<String> received = new LinkedBlockingQueue<>();
	private final HttpServer server;

	private StatisticsReceiver() {
		try {
			server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		} catch (IOException failure) {
			throw new UncheckedIOException("Could not stand in for FastStats", failure);
		}
		server.createContext("/", this::receive);
		server.start();
	}

	/** Returns the receiver of a scenario's server or proxy, which has an address of its own. */
	public static @NotNull StatisticsReceiver of(@NotNull String scenario) {
		return OF_SCENARIOS.computeIfAbsent(scenario, ignored -> new StatisticsReceiver());
	}

	/** Returns where the statistics are sent. */
	public @NotNull String address() {
		return "http://127.0.0.1:" + server.getAddress().getPort();
	}

	/** Waits for what is sent first, half a minute after the server or proxy started. */
	@NotNull String metrics() throws InterruptedException {
		String metrics = received.poll(Duration.ofSeconds(60).toMillis(), TimeUnit.MILLISECONDS);
		if (metrics == null) throw new AssertionError("No statistics were sent within a minute");

		return metrics;
	}

	private void receive(HttpExchange exchange) throws IOException {
		try (exchange; InputStream body = new GZIPInputStream(exchange.getRequestBody())) {
			received.add(new String(body.readAllBytes(), StandardCharsets.UTF_8));

			byte[] answer = "{}".getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(200, answer.length);
			exchange.getResponseBody().write(answer);
		}
	}
}
