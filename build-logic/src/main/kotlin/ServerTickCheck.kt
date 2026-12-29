import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ArchiveOperations
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.TaskAction
import javax.inject.Inject

/**
 * Checks that no class of a NeoForge mod's jar names the tick of the whole server or of a world. A server that ticks the
 * parts of its worlds side by side has to bring all of them to a halt in every tick for a mod that listens to one. What
 * Tabster does each second it does with the tick of the player it is about.
 */
abstract class ServerTickCheck : DefaultTask() {
    /** The mod's jar, with the libraries it carries. */
    @get:InputFile
    abstract val jar: RegularFileProperty

    @get:Inject
    protected abstract val archives: ArchiveOperations

    init {
        description = "Checks that nothing in the mod's jar listens to the server's or a world's tick."
        group = "verification"
    }

    @TaskAction
    fun check() {
        val listening = mutableListOf<String>()
        archives.zipTree(jar.get()).matching { include("**/*.class") }.visit {
            if (!isDirectory && file.readText(Charsets.ISO_8859_1).let { text -> SERVER_TICKS.any(text::contains) }) listening.add(path)
        }
        if (listening.isNotEmpty()) throw GradleException("These classes name the server's or a world's tick event: $listening")
    }

    private companion object {
        val SERVER_TICKS = listOf("event/tick/ServerTickEvent", "event/tick/LevelTickEvent")
    }
}
