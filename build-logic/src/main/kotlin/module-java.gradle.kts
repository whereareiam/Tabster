// Every module of Tabster: Java 21, Lombok, the annotations, JUnit and the architecture check.
plugins {
	`java-library`
	id("io.freefair.lombok")
	id("me.whereareiam.toolkit.architecture")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

group = "me.whereareiam.tabster"

// Compilation and tests use Java 21 whichever Java runs Gradle; Minecraft 1.21.1 runs on it.
java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(21))
	}
}

dependencies {
	add("compileOnly", libs.findLibrary("annotations").get())

	add("testImplementation", libs.findLibrary("junit-jupiter").get())
	add("testImplementation", libs.findLibrary("annotations").get())

	add("testRuntimeOnly", libs.findLibrary("junit-platform").get())
}

tasks.withType<JavaCompile>().configureEach {
	options.encoding = "UTF-8"
}

tasks.withType<Test>().configureEach {
	useJUnitPlatform()
}
