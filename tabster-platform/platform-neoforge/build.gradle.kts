plugins {
	alias(libs.plugins.attache)
	id("net.neoforged.moddev")
	id("module-assembly")
}

description = "Tabster on NeoForge: the server mod tabster, which filters what players send and wires the parts"

/** The modules the mod is made of, whose classes and Attache descriptors its jar carries. */
val parts = listOf(":tabster-api", ":tabster-common", ":tabster-adapter-brigadier", ":tabster-adapter-command")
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
 * server installs) loads one version of each for every mod.
 */
dependencies {
	implementation(projects.tabsterAdapterBrigadier)
	implementation(projects.tabsterAdapterCommand)
	implementation(projects.tabsterCommon)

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
	archiveBaseName.set("Tabster-NEOFORGE")
	parts.forEach { from(it.output) }
}
