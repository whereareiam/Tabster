plugins {
	id("module-plugin")
}

description = "Tabster on Spigot: the plugin Tabster, which reads commands from the packets PacketEvents shows it"

dependencies {
	implementation(projects.tabsterPlatform.platformBukkit.bukkitCommon)
	implementation(libs.attache.bukkit)

	// Spigot has no Adventure. The one adventure-platform-bukkit is built for comes with it.
	listOf("api", "nbt", "text-minimessage", "text-serializer-gson", "text-serializer-json-legacy-impl", "text-serializer-legacy",
		"text-serializer-plain").forEach { attache("net.kyori:adventure-$it:${libs.versions.adventure.asProvider().get()}") }
	attache(libs.adventure.platform.bukkit)
	attache(libs.cloud.paper)
	attache(libs.keystone.platform.bukkit)

	compileOnly(libs.packetevents.api)
	compileOnly(libs.spigot.api)

	testImplementation(libs.spigot.api)
}

/** The Adventure of Tabster alone, which never meets the one PacketEvents brings. */
val adventure = mapOf(
	"net.kyori.adventure" to "me.whereareiam.tabster.library.adventure",
	"net.kyori.option" to "me.whereareiam.tabster.library.option",
)

attache {
	adventure.forEach { (pattern, relocated) -> relocate(pattern.replace(".", "{}"), relocated) }
}

tasks.shadowJar {
	archiveBaseName.set("Tabster-SPIGOT")
	adventure.forEach { (pattern, relocated) -> relocate(pattern, relocated) }
}
