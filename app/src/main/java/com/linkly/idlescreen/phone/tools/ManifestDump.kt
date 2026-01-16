package com.linkly.idlescreen.phone.tools

import com.linkly.idlescreen.phone.plugin.PayAppModuleRegistry
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Helper for build-time: dump each module's manifest to a JSON file.
 *
 * This is intended to be called from a Gradle run task on the JVM.
 */
object ModuleManifestDumper {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    /**
     * @param outputDir directory where JSON files will be written
     */
    @JvmStatic
    fun dumpAllManifests(outputDir: File) {
        // Ensure the directory exists
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }

        // Make sure all modules are created/registered
        val modules = PayAppModuleRegistry.getOrCreateModules()

        modules.forEach { moduleWrapper ->
            val engine = moduleWrapper.enginePlugin ?: return@forEach
            val manifest = engine.manifest

            // File name: <moduleId>.manifest.json
            val safeId = manifest.moduleId.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val outFile = File(outputDir, "$safeId.manifest.json")

            val jsonString = json.encodeToString(manifest)
            outFile.writeText(jsonString)
        }
    }
}

/**
 * Simple entrypoint so this tool can be run via `java -cp` or a Gradle JavaExec task.
 * Usage: main <outputDirPath>
 */
fun main(args: Array<String>) {
    val outPath = args.getOrNull(0)
        ?: error("Output directory path required as first argument")
    val outDir = File(outPath)
    ModuleManifestDumper.dumpAllManifests(outDir)
}
