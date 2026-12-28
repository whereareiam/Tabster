plugins {
	alias(libs.plugins.attache)
	id("module-java")
}

description = "Tabster's own commands, /tabster: Cloud's annotated executors shaped by commands.yml through Commandant"

dependencies {
	api(projects.tabsterApi)
	api(projects.tabsterCommon)

	attacheApi(libs.cloud.annotations)
	attacheApi(libs.commandant)
	attacheApi(libs.keystone.api)

	attache(libs.configura)
	attache(libs.guice)

	compileOnly(libs.adventure.api)
	compileOnly(libs.cloud.core)

	testRuntimeOnly(libs.strata)
	testRuntimeOnly(libs.strata.adapter.configura)
}
