plugins {
	`kotlin-dsl`
}

kotlin {
	jvmToolchain(21)
}

dependencies {
	implementation(libs.attache.gradle.plugin)
	implementation(libs.lombok.plugin)
	implementation(libs.shadow.gradle.plugin)
	implementation(libs.toolkit.architecture)
	implementation(libs.toolkit.publish.maven)
}
