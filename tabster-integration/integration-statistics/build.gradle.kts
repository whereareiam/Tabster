plugins {
	id("module-java")
}

description = "Tabster's anonymous usage statistics, which Statistica sends to FastStats"

// Statistica comes in the platform's jar, relocated: a mod's FastStats would clash with the copy another mod brings.
dependencies {
	api(libs.statistica.common)

	implementation(projects.tabsterApi)
	implementation(libs.guice)
	implementation(libs.slf4j.api)
}
