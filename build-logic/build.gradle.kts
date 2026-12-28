plugins {
	`kotlin-dsl`
}

kotlin {
	jvmToolchain(21)
}

dependencies {
	implementation(libs.lombok.plugin)
	implementation(libs.toolkit.architecture)
	implementation(libs.toolkit.publish.maven)
}
