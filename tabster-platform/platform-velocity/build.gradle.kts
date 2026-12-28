plugins {
	id("module-plugin")
}

description = "Tabster on Velocity: the plugin tabster, which filters the proxy's commands and those of the servers behind it"

// Velocity 4 runs on Java 25, and its API is built for it.
java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(25))
	}
}

dependencies {
	implementation(libs.attache.velocity)
	implementation(libs.statistica.platform.velocity) {
		capabilities { requireCapability("me.whereareiam:statistica-platform-velocity-faststats") }
		// Velocity has Gson.
		exclude(group = "com.google.code.gson")
	}

	attache(libs.cloud.velocity)
	attache(libs.keystone.platform.velocity)

	compileOnly(libs.packetevents.api)
	compileOnly(libs.velocity.api)

	testImplementation(libs.velocity.api)
}

tasks.shadowJar {
	archiveBaseName.set("Tabster-VELOCITY")
}
