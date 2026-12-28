plugins {
	java
	alias(libs.plugins.anvil)
	alias(libs.plugins.anvil.junit)
	alias(libs.plugins.anvil.platform.neoforge)
	alias(libs.plugins.anvil.capability.default)
}

description = "Live journeys: the packaged mod on a real NeoForge server with simulated players"

java {
	toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

dependencies {
	anvilRuntimeOnly(libs.anvil.protocol.mcprotocol)
}

/** One jar and nothing it depends on, built before the journeys that install it. */
fun jar(dependency: Dependency): Configuration = configurations.detachedConfiguration(dependency).apply { isTransitive = false }

anvil {
	acceptEula()
	engine {
		protocolLibrary("mcprotocol")
		processors.set(4)
		processPriority.set("low")
	}

	artifact("tabster", jar(dependencies.project(":tabster-platform:platform-neoforge", "shadowRuntimeElements")))
	artifact("attache", jar(dependencies.create(libs.attache.neoforge.get())))
}

// The check runs no journey, but it compiles them.
tasks.check { dependsOn(tasks.named("anvilClasses")) }
