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
	id("net.neoforged.moddev.repositories") version "2.0.152"
}

dependencyResolutionManagement {
	repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)

	repositories {
		exclusiveContent {
			forRepository { maven("https://registry.whereareiam.me/maven/packages") }
			filter {
				includeGroupAndSubgroups("me.whereareiam")
				// Keystone's builds of adventure-platform-mod, which have a fourth number, such as 6.0.1.1
				includeVersionByRegex("net\\.kyori", "adventure-platform-.*", "\\d+(\\.\\d+){3}")
			}
		}
		exclusiveContent {
			forRepository { maven("https://repo.faststats.dev/releases") }
			filter { includeGroup("dev.faststats.metrics") }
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
include(":tabster-integration:integration-statistics")
include(":tabster-platform:platform-neoforge")
include(":tabster-testing")
