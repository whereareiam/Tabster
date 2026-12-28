plugins {
	id("module-java")
}

description = "Tabster on Brigadier's command trees: what a player typed, the tree their client gets, and what is hidden"

dependencies {
	api(projects.tabsterApi)

	// Every platform brings Brigadier.
	compileOnly(libs.brigadier)

	testImplementation(projects.tabsterCommon)
	testImplementation(libs.brigadier)
}
