package com.linkly.idlescreen.phone.manifestdumper

import com.linkly.idlescreen.phone.plugin.PayAppModuleRegistry
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

object ModuleManifestDumperJvm {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun dumpAllManifests(outputDir: File) {
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }

        val modules = PayAppModuleRegistry.getOrCreateModules()
        modules.forEach { moduleWrapper ->
            val engine = moduleWrapper.enginePlugin ?: return@forEach
            val manifest = engine.manifest

            val safeId = manifest.moduleId.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val outFile = File(outputDir, "$safeId.manifest.json")

            val jsonString = json.encodeToString(manifest)
            outFile.writeText(jsonString)
        }
    }
}

fun main(args: Array<String>) {
    val outPath = args.getOrNull(0) ?: "build/module-manifests"
    val outDir = File(outPath)
    ModuleManifestDumperJvm.dumpAllManifests(outDir)
}
