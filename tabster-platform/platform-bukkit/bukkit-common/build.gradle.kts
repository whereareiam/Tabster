plugins {
	id("module-java")
}

description = "What Tabster shares on Paper and Spigot: their players, what they send, and how the plugin starts and stops"

dependencies {
	api(projects.tabsterPlatform.platformCommon)
	api(libs.statistica.platform.bukkit) {
		capabilities { requireCapability("me.whereareiam:statistica-platform-bukkit-faststats") }
		// Servers have Gson.
		exclude(group = "com.google.code.gson")
	}

	compileOnly(libs.adventure.api)
	compileOnly(libs.attache.api)
	compileOnly(libs.spigot.api)

	testImplementation(testFixtures(projects.tabsterPlatform.platformCommon))
	testImplementation(libs.spigot.api)
}
