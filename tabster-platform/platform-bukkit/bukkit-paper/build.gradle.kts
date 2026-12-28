plugins {
	id("module-plugin")
}

description = "Tabster on Paper: the plugin Tabster, which reads commands from Paper's events or, where it is installed, PacketEvents"

dependencies {
	implementation(projects.tabsterPlatform.platformBukkit.bukkitCommon)
	implementation(libs.attache.paper)

	attache(libs.cloud.paper)
	attache(libs.keystone.platform.paper)

	compileOnly(libs.packetevents.api)
	compileOnly(libs.paper.api)

	testImplementation(testFixtures(projects.tabsterPlatform.platformCommon))
	testImplementation(libs.paper.api)
}

tasks.shadowJar {
	archiveBaseName.set("Tabster-PAPER")
}
