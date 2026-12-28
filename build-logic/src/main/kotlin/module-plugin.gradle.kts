import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

// Tabster as a plugin of a server or proxy: one jar with Tabster's own classes, Attache, and Statistica with FastStats.
// Attache downloads every other library on the first start. Plugins share the server's class path or meet each other's
// copies, so what the jar carries and what it downloads is renamed below me.whereareiam.tabster.library.
plugins {
	id("me.whereareiam.attache")
	id("com.gradleup.shadow")
	id("module-assembly")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

val library = "me.whereareiam.tabster.library"
val shaded = mapOf(
	"me.whereareiam.attache" to "$library.attache",
	"me.whereareiam.statistica" to "$library.statistica",
	"dev.faststats" to "$library.faststats",
)
val downloaded = mapOf(
	"com.google.inject" to "$library.guice",
	"com.google.common" to "$library.guava",
	"com.fasterxml.jackson" to "$library.jackson",
	"org.yaml.snakeyaml" to "$library.snakeyaml",
)

dependencies {
	add("implementation", project(":tabster-adapter-packetevents"))
	add("implementation", project(":tabster-platform:platform-common"))

	// What each platform's library manager extends, which Attache brings to the jar but not to the compiler.
	add("compileOnly", libs.findLibrary("attache-common").get())
}

attache {
	// Attache's descriptor is relocated like a class, which {} instead of a dot keeps a pattern from.
	downloaded.forEach { (pattern, relocated) -> relocate(pattern.replace(".", "{}"), relocated) }
}

tasks.named<ShadowJar>("shadowJar") {
	archiveClassifier.set("")
	mergeServiceFiles()
	(shaded + downloaded).forEach { (pattern, relocated) -> relocate(pattern, relocated) }
	exclude("META-INF/maven/**", "META-INF/versions/*/module-info.class", "module-info.class")
}

tasks.named<Jar>("jar") {
	archiveClassifier.set("plain")
}

// What each platform reads about its plugin.
tasks.named<ProcessResources>("processResources") {
	val version = project.version.toString()
	inputs.property("version", version)
	filesMatching(listOf("plugin.yml", "paper-plugin.yml", "velocity-plugin.json")) {
		expand("version" to version)
	}
}
