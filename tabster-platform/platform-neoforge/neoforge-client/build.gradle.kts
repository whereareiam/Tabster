plugins {
	id("com.gradleup.shadow")
	id("net.neoforged.moddev")
	id("module-java")
}

description = "Tabster on NeoForge: the optional client mod tabster_client, which filters client-side mod commands"

/** The modules whose pure-Java classes the client jar carries (without server libraries or Attache). */
val clientParts = listOf(
	":tabster-api",
	":tabster-adapter-brigadier",
	":tabster-platform:platform-neoforge:neoforge-protocol"
).onEach { evaluationDependsOn(it) }
	.map { project(it).sourceSets.main.get() }

val commonMain = project(":tabster-common").sourceSets.main.get()

neoForge {
	version = libs.versions.neoforge.get()

	mods {
		create("tabster_client") {
			sourceSet(sourceSets.main.get())
			clientParts.forEach { sourceSet(it) }
			sourceSet(commonMain)
		}
	}

	unitTest {
		enable()
		testedMod = mods["tabster_client"]
	}
}

dependencies {
	implementation(projects.tabsterApi)
	implementation(projects.tabsterAdapterBrigadier)
	implementation(projects.tabsterPlatform.platformNeoforge.neoforgeProtocol)
	implementation(projects.tabsterCommon)
}

tasks.processResources {
	val version = project.version.toString()
	inputs.property("version", version)
	filesMatching("META-INF/neoforge.mods.toml") {
		expand("version" to version)
	}
}

tasks.jar {
	archiveBaseName.set("Tabster-NEOFORGE-CLIENT")
	archiveClassifier.set("")
	clientParts.forEach { from(it.output) }
	from(commonMain.output) {
		include("me/whereareiam/tabster/common/reach/**")
	}
}

tasks.shadowJar {
	archiveBaseName.set("Tabster-NEOFORGE-CLIENT")
	archiveClassifier.set("shadow")
	enabled = false
}
