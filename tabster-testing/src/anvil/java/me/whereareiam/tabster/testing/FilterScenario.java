package me.whereareiam.tabster.testing;

import me.whereareiam.anvil.api.process.model.Distribution;
import me.whereareiam.anvil.api.process.model.MinecraftServer;
import me.whereareiam.anvil.api.process.type.Platforms;
import me.whereareiam.anvil.api.scenario.AnvilScenarioDefinition;
import me.whereareiam.anvil.api.scenario.model.AnvilScenario;
import me.whereareiam.anvil.api.workspace.model.AssetSource;
import me.whereareiam.anvil.api.workspace.model.WorkspaceAsset;
import me.whereareiam.anvil.api.workspace.model.WorkspaceCache;
import me.whereareiam.anvil.api.workspace.model.WorkspacePlan;
import me.whereareiam.anvil.api.workspace.type.CacheIdentity;

import java.nio.file.Path;

/**
 * A NeoForge 1.21.1 server on which everyone has a few commands and operators, who hold every permission while no mod
 * decides about them, have the group {@code staff}.
 */
public final class FilterScenario implements AnvilScenarioDefinition {
	/** Where Tabster reads the groups, in the server's folder. */
	public static final Path GROUPS = Path.of("config", "tabster", "groups");
	/**
	 * What everyone has: {@code /me}, {@code /trigger} without its {@code add}, {@code /help}, and {@code /list} without
	 * being shown it; in the Nether {@code /random} as well.
	 */
	private static final String EVERYONE = """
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
	private static final String SETS = """
			sets:
			  basics:
			    commands: [me, help]
			    unlisted: [list]
			""";
	/** What staff have: everything but one game mode. */
	private static final String STAFF = """
			groups:
			  - id: staff
			    commands: ["*"]
			    blocked: ["gamemode creative"]
			    requires:
			      - permission: tabster.group.staff
			""";

	@Override
	public AnvilScenario define() {
		MinecraftServer server = MinecraftServer.builder()
				.name("server")
				.platform(Platforms.NEOFORGE)
				.distribution(Distribution.remote("1.21.1", "21.1.266"))
				.workspace(WorkspacePlan.builder()
						.asset(mod("tabster"))
						.asset(mod("attache"))
						.cache(WorkspaceCache.builder()
								.group("attache")
								.path(Path.of("attache", "libraries"))
								.identity(CacheIdentity.PROCESS)
								.build())
						.asset(group("everyone", EVERYONE))
						.asset(group("sets", SETS))
						.asset(group("staff", STAFF))
						.asset(WorkspaceAsset.builder()
								.group("settings")
								.source(AssetSource.text("server: survival-test-1\n"))
								.target(Path.of("config", "tabster", "settings.yml"))
								.build())
						.asset(WorkspaceAsset.builder()
								.group("statistics")
								.source(AssetSource.text(StatisticsReceiver.CONFIG))
								.target(Path.of("config", "faststats", "config.properties"))
								.build())
						.build())
				.setting("level-type", "minecraft:flat")
				// The world is thrown away: written at once, its chunks keep a busy disk past the time a server has to stop.
				.setting("sync-chunk-writes", "false")
				.setting("view-distance", "2")
				.jvmArgument("-Dfaststats.metrics-server=" + StatisticsReceiver.address())
				.jvmArgument("-Dfaststats.error-tracker-server=" + StatisticsReceiver.address())
				.memoryMegabytes(1536)
				.build();

		return AnvilScenario.builder().name("tabster-neoforge-1.21.1").entrypoint(server.name()).server(server).build();
	}

	private static WorkspaceAsset mod(String artifact) {
		return WorkspaceAsset.builder()
				.group(artifact)
				.source(AssetSource.artifact(artifact))
				.target(Path.of("mods", artifact + ".jar"))
				.build();
	}

	private static WorkspaceAsset group(String id, String text) {
		return WorkspaceAsset.builder().group("groups").source(AssetSource.text(text)).target(GROUPS.resolve(id + ".yml")).build();
	}
}
