plugins {
	`java-test-fixtures`
	id("module-java")
}

description = "What Tabster's platforms share: how a player's command is refused, and the filter of those without mixins"

dependencies {
	api(projects.tabsterAdapterBrigadier)
	api(projects.tabsterAdapterCommand)
	api(projects.tabsterApi)
	api(projects.tabsterCommon)
	api(projects.tabsterIntegration.integrationStatistics)

	// Every platform brings Adventure and Brigadier, and its own part of Attache and Keystone.
	compileOnly(libs.adventure.api)
	compileOnly(libs.attache.api)
	compileOnly(libs.brigadier)
	compileOnly(libs.keystone.platform.common)

	testFixturesApi(libs.adventure.api)
	testFixturesApi(libs.brigadier)
	testFixturesApi(libs.guice)
	testFixturesApi(libs.keystone.api)
	testFixturesApi(libs.mockito)

	testFixturesCompileOnly(libs.annotations)

	// The fixtures run Tabster's own parts, whose libraries a platform loads.
	testFixturesRuntimeOnly(libs.cloud.core)
	testFixturesRuntimeOnly(libs.commandant)
	testFixturesRuntimeOnly(libs.conditia.adapter.configura)
	testFixturesRuntimeOnly(libs.conditia.common)
	testFixturesRuntimeOnly(libs.configura)
	testFixturesRuntimeOnly(libs.semantica.common)
	testFixturesRuntimeOnly(libs.semantica.source.file)
	testFixturesRuntimeOnly(libs.semantica.syntax.icu)
	testFixturesRuntimeOnly(libs.slf4j.api)
	testFixturesRuntimeOnly(libs.strata)
	testFixturesRuntimeOnly(libs.strata.adapter.configura)
}
