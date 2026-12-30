plugins {
	id("net.neoforged.moddev")
	id("module-java")
}

description = "Tabster on NeoForge: the optional network payload shared by the server and client mods"

neoForge {
	version = libs.versions.neoforge.get()

	unitTest {
		enable()
	}
}

dependencies {
	api(projects.tabsterCommon)
}
