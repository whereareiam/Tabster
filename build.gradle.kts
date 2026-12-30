import me.whereareiam.toolkit.shipshape.rule.language.LanguageRules
import me.whereareiam.toolkit.versioning.extension.ToolkitVersioningExtension

plugins {
	// Here for the defaults every module's descriptor takes, and in the modules that declare libraries.
	alias(libs.plugins.attache)
	alias(libs.plugins.toolkit.shipshape)
	alias(libs.plugins.toolkit.versioning)
	alias(libs.plugins.toolkit.distribution)
}

description = "Tabster: players see and run only the commands their groups list"

// The release's version from VERSION, or a development build named after the last release and the commits since.
allprojects {
	version = rootProject.extensions.getByType<ToolkitVersioningExtension>().resolvedVersion().get()
}

// Files a development build or a release ships; assembleDistribution writes them to build/distribution.
toolkitDistribution {
	file("API", ":tabster-api", "jar")
	file("NEOFORGE", ":tabster-platform:platform-neoforge:neoforge-server", "shadowJar")
	file("PAPER", ":tabster-platform:platform-bukkit:bukkit-paper", "shadowJar")
	file("SPIGOT", ":tabster-platform:platform-bukkit:bukkit-spigot", "shadowJar")
	file("VELOCITY", ":tabster-platform:platform-velocity", "shadowJar")
}

attache {
	transitive.set(true)
	repository("https://registry.whereareiam.me/maven/packages")
}

// Every module's Java and build files are held to the general rules, a task per subject; `check` runs them.
shipshape {
	packageRoots.add("me.whereareiam.tabster")
	javaRelease = 21
	roleFolders.add("mixin")

	exempt(LanguageRules.CATCHES_EVERYTHING, "me.whereareiam.tabster.integration.statistics.TabsterStatistics",
		"Statistics never keep the server from filtering, whatever their library throws")
	listOf("bukkit.common.TabsterPlugin", "velocity.VelocityTabster").forEach { plugin ->
		exempt(LanguageRules.CATCHES_EVERYTHING, "me.whereareiam.tabster.platform.$plugin",
			"Whatever keeps the plugin from starting, the server stops instead of showing every command")
	}
	exempt(LanguageRules.FORCED_STATIC, "me.whereareiam.tabster.platform.neoforge.TabsterDoor.commands",
		"The game makes the mixins, which reach Tabster's parts only statically")
	exempt(LanguageRules.FORCED_STATIC, "me.whereareiam.tabster.platform.neoforge.client.ClientCommandDoor.filter",
		"The game makes the client mixins, which reach Tabster's client filter only statically")
	exempt(LanguageRules.FORCED_STATIC, "me.whereareiam.tabster.platform.neoforge.mixin.ClientCommandHandlerMixin.commands",
		"Shadows NeoForge's own static client command dispatcher field")
}
