import me.whereareiam.toolkit.architecture.model.ArchitectureExtension

plugins {
	id("module-java")
}

// Puts the parts together that run on a platform, so it may depend on all of them.
extensions.configure<ArchitectureExtension> {
	kind = assembly
}
