package me.whereareiam.tabster.testing.scenario;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.anvil.api.process.model.Distribution;
import me.whereareiam.anvil.api.process.model.MinecraftServer;
import me.whereareiam.anvil.api.scenario.AnvilScenarioDefinition;
import me.whereareiam.anvil.api.scenario.model.AnvilScenario;

/**
 * A server on which everyone has a few commands and operators, who hold every permission while nothing else decides
 * about them, have the group {@code staff}. Each platform's oldest and newest server stand for those between.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class FilterScenario implements AnvilScenarioDefinition {
	/**
	 * What everyone has: {@code /me}, {@code /trigger} without its {@code add}, {@code /help}, and {@code /list} without
	 * being shown it; in the Nether {@code /random} as well.
	 */
	static final String EVERYONE = """
			conditions:
			  survival:
			    - server: survival-*
			groups:
			  - id: everyone
			    includes: [basics]
			    commands: [trigger]
			    except: ["trigger * add"]
			    groups:
			      - id: nether
			        commands: [random]
			        requires:
			          - world: "*:the_nether"
			    requires:
			      - condition: survival
			""";
	static final String SETS = """
			sets:
			  basics:
			    commands: [me, help]
			    unlisted: [list]
			""";
	/** What staff have: everything but one game mode. */
	static final String STAFF = """
			groups:
			  - id: staff
			    commands: ["*"]
			    blocked: ["gamemode creative"]
			    requires:
			      - permission: tabster.group.staff
			""";

	private final String name;
	private final Platform platform;
	private final Distribution distribution;
	private final boolean packetEvents;

	@Override
	public AnvilScenario define() {
		Installation installation = new Installation(platform).tabster()
				.groups("everyone", EVERYONE)
				.groups("sets", SETS)
				.groups("staff", STAFF)
				.settings("server: survival-test-1\n");
		if (platform == Platform.PAPER) installation.other(Servers.PERMISSIONS);
		if (packetEvents) installation.plugin("packetevents-bukkit");

		MinecraftServer server = Servers.server("server", platform, distribution)
				.workspace(installation.plan())
				.jvmArguments(Installation.statistics("tabster-" + name))
				.build();

		return AnvilScenario.builder().name("tabster-" + name).entrypoint(server.name()).server(server).build();
	}

	/** NeoForge 1.21.1. */
	public static final class NeoForge extends FilterScenario {
		public NeoForge() {
			super("neoforge-1.21.1", Platform.NEOFORGE, Distribution.remote("1.21.1", "21.1.266"), false);
		}
	}

	/** The oldest Paper, which Anvil has no players for. */
	public static final class OldestPaper extends FilterScenario {
		public OldestPaper() {
			super("paper-1.21.10", Platform.PAPER, Distribution.remote("1.21.10", "130"), false);
		}
	}

	/** The Paper after the oldest, without PacketEvents. */
	public static final class EarlyPaper extends FilterScenario {
		public EarlyPaper() {
			super("paper-1.21.11", Platform.PAPER, Servers.PAPER, false);
		}
	}

	/** The newest Paper, without PacketEvents. */
	public static final class NewestPaper extends FilterScenario {
		public NewestPaper() {
			super("paper-26.3", Platform.PAPER, Distribution.remote("26.3", "249"), false);
		}
	}

	/** The newest Paper with PacketEvents, which Tabster then uses. */
	public static final class PaperWithPacketEvents extends FilterScenario {
		public PaperWithPacketEvents() {
			super("paper-26.3-packetevents", Platform.PAPER, Distribution.remote("26.3", "249"), true);
		}
	}

	/** The oldest Spigot. */
	public static final class OldestSpigot extends FilterScenario {
		public OldestSpigot() {
			super("spigot-1.21.1", Platform.SPIGOT, Distribution.pinned("1.21.1",
					"dc5508243bc6cb3208314ee39057f7c1b18544ed133b2928cc56eff17095cabe"), true);
		}
	}

	/** The newest Spigot. */
	public static final class NewestSpigot extends FilterScenario {
		public NewestSpigot() {
			super("spigot-26.3", Platform.SPIGOT, Distribution.pinned("26.3",
					"b5cea2f7971895b8daa8d78681a32c41683d88cca8c8c8c2a394e2440509b2be"), true);
		}
	}
}
