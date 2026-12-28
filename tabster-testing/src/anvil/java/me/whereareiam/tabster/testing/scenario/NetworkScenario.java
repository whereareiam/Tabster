package me.whereareiam.tabster.testing.scenario;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.anvil.api.process.model.Distribution;
import me.whereareiam.anvil.api.process.model.MinecraftProxy;
import me.whereareiam.anvil.api.process.model.MinecraftServer;
import me.whereareiam.anvil.api.scenario.AnvilScenarioDefinition;
import me.whereareiam.anvil.api.scenario.model.AnvilScenario;
import me.whereareiam.anvil.api.workspace.model.WorkspacePlan;

/**
 * A Velocity proxy with Tabster in front of two Paper servers without it, {@code survival-1} and {@code private-1}.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class NetworkScenario implements AnvilScenarioDefinition {
	/** What everyone has: a few commands anywhere, and more by the server, the world and the proxy they are on. */
	private static final String GROUPS = """
			groups:
			  - {id: everyone, commands: [me], unlisted: [list], requires: []}
			  - {id: travel, commands: [server], requires: [{proxy: eu-*}]}
			  - {id: american, commands: [teammsg], requires: [{proxy: us-*}]}
			  - {id: private, commands: [msg], requires: [{server: private-*}]}
			  - {id: nether, commands: [random], requires: [{world: "*:the_nether"}]}
			""";
	private static final String PROXY_ONLY = "groups: [{id: everyone, commands: [help], requires: []}]\n";

	private final String name;
	private final Distribution velocity;
	private final String filter;
	private final String groups;

	@Override
	public AnvilScenario define() {
		MinecraftServer survival = backend("survival-1");
		MinecraftServer secret = backend("private-1");
		MinecraftProxy proxy = MinecraftProxy.builder()
				.name("proxy")
				.platform(Platform.VELOCITY.anvil())
				.distribution(velocity)
				.workspace(new Installation(Platform.VELOCITY).tabster()
						.plugin("packetevents-velocity")
						.groups("everyone", groups)
						.settings("server: eu-1\nproxy:\n  filter: " + filter + "\n")
						.plan())
				.jvmArguments(Installation.statistics("tabster-" + name))
				.setting("advanced.login-ratelimit", "0")
				.setting("advanced.command-rate-limit", "0")
				.setting("advanced.forward-commands-if-rate-limited", "false")
				.server(survival.name())
				.server(secret.name())
				.defaultServer(survival.name())
				.build();

		return AnvilScenario.builder()
				.name("tabster-" + name)
				.entrypoint(proxy.name())
				.server(survival)
				.server(secret)
				.proxy(proxy)
				.build();
	}

	private static MinecraftServer backend(String name) {
		return Servers.server(name, Platform.PAPER, Servers.PAPER)
				.workspace(WorkspacePlan.builder().asset(Servers.PERMISSIONS).build())
				.build();
	}

	/** The newest Velocity, filtering its own commands and those of the servers. */
	public static final class Everything extends NetworkScenario {
		public Everything() {
			super("velocity-4.3.1", Distribution.remote("4.3.1", "45"), "ALL", GROUPS);
		}
	}

	/** The oldest Velocity, filtering only its own commands. */
	public static final class OwnCommands extends NetworkScenario {
		public OwnCommands() {
			super("velocity-4.0.0-own", Distribution.remote("4.0.0", "6"), "PROXY", PROXY_ONLY);
		}
	}
}
