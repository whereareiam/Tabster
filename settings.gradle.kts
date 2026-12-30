rootProject.name = "Tabster"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
	includeBuild("build-logic")

	repositories {
		exclusiveContent {
			forRepository { maven("https://registry.whereareiam.me/maven/packages") }
			filter { includeGroupAndSubgroups("me.whereareiam") }
		}
		gradlePluginPortal()
		mavenCentral()
	}
}

plugins {
	// Adds the repositories of Minecraft and NeoForge, and brings ModDevGradle along.
	id("net.neoforged.moddev.repositories") version "2.0.151"
}

dependencyResolutionManagement {
	repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)

	repositories {
		exclusiveContent {
			forRepository { maven("https://registry.whereareiam.me/maven/packages") }
			filter {
				includeGroupAndSubgroups("me.whereareiam")
				// What Attache renames packages with.
				includeModule("me.lucko", "jar-relocator")
				// Keystone's builds of adventure-platform-mod, which have a fourth number, such as 6.0.1.1
				includeVersionByRegex("net\\.kyori", "adventure-platform-.*", "\\d+(\\.\\d+){3}")
			}
		}
		exclusiveContent {
			forRepository { maven("https://repo.faststats.dev/releases") }
			filter { includeGroup("dev.faststats.metrics") }
		}
		exclusiveContent {
			forRepository { maven("https://repo.codemc.io/repository/maven-releases/") }
			filter { includeGroup("com.github.retrooper") }
		}
		// Paper's and Velocity's own, and the Spigot API's snapshots.
		maven("https://repo.papermc.io/repository/maven-public/")
		exclusiveContent {
			forRepository { maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/") }
			filter { includeGroup("org.spigotmc") }
		}
		// PacketEvents as administrators install it, for the journeys.
		exclusiveContent {
			forRepository { maven("https://api.modrinth.com/maven") }
			filter { includeGroup("maven.modrinth") }
		}
		mavenCentral()

		// The protocol library Anvil's simulated players speak with.
		maven("https://repo.opencollab.dev/main/")
		maven("https://repo.opencollab.dev/maven-snapshots/")
	}
}

include(":tabster-api")
include(":tabster-common")
include(":tabster-adapter-brigadier")
include(":tabster-adapter-command")
include(":tabster-adapter-packetevents")
include(":tabster-integration:integration-statistics")
include(":tabster-platform:platform-common")
include(":tabster-platform:platform-bukkit:bukkit-common")
include(":tabster-platform:platform-bukkit:bukkit-paper")
include(":tabster-platform:platform-bukkit:bukkit-spigot")
include(":tabster-platform:platform-neoforge:neoforge-protocol")
include(":tabster-platform:platform-neoforge:neoforge-server")
include(":tabster-platform:platform-neoforge:neoforge-client")
include(":tabster-platform:platform-velocity")
include(":tabster-testing")
