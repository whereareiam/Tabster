plugins {
	alias(libs.plugins.attache)
	// Attache brings Shadow along.
	id("com.gradleup.shadow")
	id("net.neoforged.moddev")
	id("module-assembly")
}

description = "Tabster on NeoForge: the server mod tabster, which filters what players send and wires the parts"

/** The modules the mod is made of, whose classes and Attache descriptors its jar carries. */
val parts = listOf(":tabster-api", ":tabster-common", ":tabster-adapter-brigadier", ":tabster-adapter-command",
	":tabster-integration:integration-statistics", ":tabster-platform:platform-common",
	":tabster-platform:platform-neoforge:neoforge-protocol", ":tabster-platform:platform-neoforge:neoforge-client")
	.onEach { evaluationDependsOn(it) }
	.map { project(it).sourceSets.main.get() }

neoForge {
	version = libs.versions.neoforge.get()

	mods {
		create("tabster") {
			sourceSet(sourceSets.main.get())
			parts.forEach { sourceSet(it) }
		}
	}

	// Unit tests run in a loaded game, Tabster loaded as it is in a development run.
	unitTest {
		enable()
		testedMod = mods["tabster"]
	}

	runs {
		// A server to try Tabster on: ./gradlew :tabster-platform:platform-neoforge:runServer (its files in run/)
		create("server") {
			server()
		}
	}
}

/*
 * The libraries are not inside the jar: each module declares them to Attache, whose locator (attache-neoforge, a mod the
 * server installs) loads one version of each for every mod. Statistica and FastStats alone are inside, relocated, since
 * other mods bring FastStats under its own name in their jars.
 */
dependencies {
	implementation(projects.tabsterAdapterBrigadier)
	implementation(projects.tabsterAdapterCommand)
	implementation(projects.tabsterCommon)
	implementation(projects.tabsterIntegration.integrationStatistics)
	implementation(projects.tabsterPlatform.platformCommon)
	implementation(projects.tabsterPlatform.platformNeoforge.neoforgeProtocol)
	implementation(projects.tabsterPlatform.platformNeoforge.neoforgeClient)
	implementation(libs.statistica.platform.neoforge) {
		capabilities { requireCapability("me.whereareiam:statistica-platform-neoforge-faststats") }
	}

	attache(libs.cloud.neoforge)
	attache(libs.commandant.neoforge)
	attache(libs.keystone.platform.neoforge)

	"additionalRuntimeClasspath"(libs.attache.neoforge)

	"neoForgeTestLibraries"(libs.attache.neoforge)
}

attache {
	// The unit tests' game has the libraries from Attache's locator, not from their class path.
	librariesOnTestRuntime.set(false)
	// Cloud's mod nests what it needs.
	library(libs.cloud.neoforge) {
		transitive.set(false)
	}
}

tasks.processResources {
	val version = project.version.toString()
	inputs.property("version", version)
	filesMatching("META-INF/neoforge.mods.toml") {
		expand("version" to version)
	}
}

tasks.jar {
	archiveClassifier.set("plain")
	parts.forEach { part ->
		from(part.output) {
			exclude("META-INF/neoforge.mods.toml")
		}
	}
}

/** The libraries inside the jar, and nothing else of the class path, which holds the game. */
val shipped = configurations.create("shipped") {
	isCanBeConsumed = false
	attributes.attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
}

dependencies {
	shipped(libs.statistica.platform.neoforge) {
		capabilities { requireCapability("me.whereareiam:statistica-platform-neoforge-faststats") }
	}
}

tasks.shadowJar {
	archiveBaseName.set("Tabster-NEOFORGE")
	archiveClassifier.set("")
	parts.forEach { part ->
		from(part.output) {
			exclude("META-INF/neoforge.mods.toml")
		}
	}
	configurations = listOf(shipped)

	dependencies {
		include { it.moduleName.startsWith("statistica-") || it.moduleGroup == "dev.faststats.metrics" }
	}
	mergeServiceFiles()
	relocate("me.whereareiam.statistica", "me.whereareiam.tabster.library.statistica")
	relocate("dev.faststats", "me.whereareiam.tabster.library.faststats")
	exclude("META-INF/maven/**", "META-INF/versions/*/module-info.class", "module-info.class")
}
