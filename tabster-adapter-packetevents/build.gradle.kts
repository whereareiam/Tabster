plugins {
	id("module-java")
}

description = "Tabster on the packets a server sends its players' clients, which PacketEvents reads and changes"

dependencies {
	api(projects.tabsterAdapterBrigadier)
	api(projects.tabsterApi)

	// Every platform brings Brigadier, and an administrator installs PacketEvents, whose ids are Adventure's keys.
	compileOnly(libs.adventure.api)
	compileOnly(libs.brigadier)
	compileOnly(libs.packetevents.api)

	testImplementation(projects.tabsterCommon)
	testImplementation(libs.adventure.api)
	testImplementation(libs.brigadier)
	testImplementation(libs.packetevents.api)

	testRuntimeOnly(libs.gson)
}
