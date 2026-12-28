plugins {
	alias(libs.plugins.attache)
	// Exports the English of the declared texts to translations/en/, and fails `check` while that file is behind.
	alias(libs.plugins.semantica)
	id("module-java")
}

description = "Tabster without a platform: the group files, what they allow, and Tabster's texts"

dependencies {
	api(projects.tabsterApi)

	attacheApi(libs.configura)
	attacheApi(libs.guice)
	attacheApi(libs.semantica.common)
	attacheApi(libs.semantica.source.file)

	attache(libs.semantica.syntax.icu)

	compileOnly(libs.slf4j.api)

	annotationProcessor(libs.semantica.processor)

	testRuntimeOnly(libs.slf4j.api)
}

semantica {
	translations.set(rootProject.layout.projectDirectory.dir("translations"))
	styled.set(true)
}
