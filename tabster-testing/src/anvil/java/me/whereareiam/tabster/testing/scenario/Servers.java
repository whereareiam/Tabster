package me.whereareiam.tabster.testing.scenario;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.anvil.api.process.model.Distribution;
import me.whereareiam.anvil.api.process.model.MinecraftServer;
import me.whereareiam.anvil.api.workspace.model.AssetSource;
import me.whereareiam.anvil.api.workspace.model.WorkspaceAsset;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;

/**
 * The servers of the journeys, whose worlds are flat and thrown away.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class Servers {
	/** The Paper on which the proxy's journeys take place. */
	static final Distribution PAPER = Distribution.remote("1.21.11", "132");

	/** Gives everyone the commands of the journeys that Paper keeps for operators and the game does not. */
	static final WorkspaceAsset PERMISSIONS = WorkspaceAsset.builder()
			.group("permissions")
			.source(AssetSource.text("""
					minecraft.command.list: {default: true}
					minecraft.command.random: {default: true}
					"""))
			.target(Path.of("permissions.yml"))
			.build();

	static @NotNull MinecraftServer.MinecraftServerBuilder server(
			@NotNull String name,
			@NotNull Platform platform,
			@NotNull Distribution distribution
	) {
		return MinecraftServer.builder()
				.name(name)
				.platform(platform.anvil())
				.distribution(distribution)
				.setting("level-type", "minecraft:flat")
				.setting("difficulty", "peaceful")
				// Simulated players do not fall, so one teleported into the air would be kicked for flying.
				.setting("allow-flight", "true")
				// The world is thrown away: written at once, its chunks keep a busy disk past the time a server has to stop.
				.setting("sync-chunk-writes", "false")
				.setting("view-distance", "2")
				.memoryMegabytes(platform == Platform.NEOFORGE ? 1536 : 1024);
	}
}
