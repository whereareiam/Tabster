package me.whereareiam.tabster.testing;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

/**
 * Stands for FastStats, so a journey sees exactly what would leave a server and nothing reaches the real one.
 */
final class StatisticsReceiver {
	/** FastStats' settings with everything on, which it otherwise only writes on a server's first start. */
	static final String CONFIG = """
			enabled=true
			submitMetrics=true
			submitAdditionalMetrics=true
			submitErrors=true
			serverId=7f1c2f0e-5a6b-4d1e-9c55-0d8f3f1f6a11
			debug=false
			configVersion=3
			""";

	private static final BlockingQueue<String> RECEIVED = new LinkedBlockingQueue<>();
	private static final HttpServer SERVER = start();

	private StatisticsReceiver() {
	}

	static String address() {
		return "http://127.0.0.1:" + SERVER.getAddress().getPort();
	}

	/** Waits for what the server sends first, half a minute after it started. */
	static String metrics() throws InterruptedException {
		String metrics = RECEIVED.poll(Duration.ofSeconds(60).toMillis(), TimeUnit.MILLISECONDS);
		if (metrics == null) throw new AssertionError("The server sent no statistics within a minute");

		return metrics;
	}

	private static HttpServer start() {
		try {
			HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
			server.createContext("/", StatisticsReceiver::receive);
			server.start();

			return server;
		} catch (IOException failure) {
			throw new UncheckedIOException("Could not stand in for FastStats", failure);
		}
	}

	private static void receive(HttpExchange exchange) throws IOException {
		try (exchange; InputStream body = new GZIPInputStream(exchange.getRequestBody())) {
			RECEIVED.add(new String(body.readAllBytes(), StandardCharsets.UTF_8));

			byte[] answer = "{}".getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(200, answer.length);
			exchange.getResponseBody().write(answer);
		}
	}
}
