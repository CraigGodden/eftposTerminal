plugins {
    kotlin("jvm") version "2.0.20"
    id("org.jetbrains.kotlin.plugin.serialization")
}

dependencies {
    implementation(project(":app"))
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
}

kotlin {
    jvmToolchain(17)
}

tasks.register<JavaExec>("generateModuleManifests") {
    group = "build"
    description = "Generate JSON manifest files for each module (JVM-only module)."

    // Use this module's runtime classpath
    classpath = sourceSets["main"].runtimeClasspath

    mainClass.set("com.linkly.idlescreen.phone.manifestdumper.MainKt")

    // Default output directory (can be overridden with args from command line)
    args = listOf("${project.buildDir}/module-manifests")
}
