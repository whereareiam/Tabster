import me.whereareiam.anvil.integration.junit.gradle.AnvilTest

plugins {
	java
	alias(libs.plugins.anvil)
	alias(libs.plugins.lombok)
	alias(libs.plugins.anvil.junit)
	alias(libs.plugins.anvil.platform.paper)
	alias(libs.plugins.anvil.platform.spigot)
	alias(libs.plugins.anvil.platform.neoforge)
	alias(libs.plugins.anvil.platform.velocity)
	alias(libs.plugins.anvil.capability.default)
}

description = "Live journeys: the packaged jars on real servers and proxies with simulated players"

java {
	toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

dependencies {
	anvilImplementation(libs.annotations)

	anvilRuntimeOnly(libs.anvil.protocol.mcprotocol)
}

/** One jar and nothing it depends on, built before the journeys that install it. */
fun jar(dependency: Dependency): Configuration = configurations.detachedConfiguration(dependency).apply { isTransitive = false }

/** The jar of one of Tabster's platforms, as it is released. */
fun platform(path: String): Configuration = jar(dependencies.project(":tabster-platform:$path", "shadowRuntimeElements"))

/**
 * Every library the plugins download on their first start, laid out as Attache keeps them. The servers start with them
 * instead of asking Maven Central, which refuses GitHub's machines once many of them do.
 */
val libraryFolders = configurations.create("libraryFolders") {
	isCanBeConsumed = false
}
rootProject.subprojects {
	val path = path
	pluginManager.withPlugin("me.whereareiam.attache") {
		libraryFolders.dependencies.add(dependencies.project(path, "attacheLibraryFolderElements"))
	}
}
val collectLibraries = tasks.register<Sync>("collectLibraries") {
	from(libraryFolders)
	into(layout.buildDirectory.dir("libraries"))
	duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

anvil {
	acceptEula()
	engine {
		protocolLibrary("mcprotocol")
		processors.set(4)
		processPriority.set("low")
	}

	artifact("neoforge", platform("platform-neoforge:neoforge-server"))
	artifact("paper", platform("platform-bukkit:bukkit-paper"))
	artifact("spigot", platform("platform-bukkit:bukkit-spigot"))
	artifact("velocity", platform("platform-velocity"))
	artifact("libraries", files(collectLibraries))
	artifact("attache", jar(dependencies.create(libs.attache.neoforge.get())))
	artifact("packetevents-bukkit", jar(dependencies.create(libs.packetevents.plugin.bukkit.get())))
	artifact("packetevents-velocity", jar(dependencies.create(libs.packetevents.plugin.velocity.get())))
}

// Each journey has servers of its own and mostly waits for them, so several run at once where there are processors for it.
val journeysAtOnce = (Runtime.getRuntime().availableProcessors() / 4).coerceIn(1, 3)
tasks.withType<AnvilTest>().configureEach {
	systemProperty("junit.jupiter.execution.parallel.enabled", "true")
	systemProperty("junit.jupiter.execution.parallel.mode.default", "concurrent")
	systemProperty("junit.jupiter.execution.parallel.config.strategy", "fixed")
	systemProperty("junit.jupiter.execution.parallel.config.fixed.parallelism", journeysAtOnce)
	systemProperty("junit.jupiter.execution.parallel.config.fixed.max-pool-size", journeysAtOnce)
}

// The check runs no journey, but it compiles them.
tasks.check { dependsOn(tasks.named("anvilClasses")) }
