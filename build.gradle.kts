import java.security.MessageDigest

plugins {
    java
}

group = "io.github.aletheiamask"
version = "0.2.1"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")

    testImplementation(platform("org.junit:junit-bom:5.11.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "failed", "skipped")
        showStandardStreams = true
    }
}

tasks.processResources {
    filteringCharset = "UTF-8"
    // Without this Gradle reuses an old plugin.yml after a version bump, and the font pack URL follows that version.
    inputs.property("version", project.version)
    filesMatching("plugin.yml") {
        expand("version" to project.version)
    }
}

// Thai font resource pack, published next to the jar on each GitHub Release. The plugin offers it to players.
val thaiFontPack by tasks.registering(Zip::class) {
    from("resourcepack/thai-font")
    archiveFileName.set("babel-museum-thai-font.zip")
    destinationDirectory.set(layout.buildDirectory.dir("libs"))
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

// The pack's SHA-1 goes into the jar, so clients can check the download and cache it.
val thaiFontHash by tasks.registering {
    val zip = thaiFontPack.flatMap { it.archiveFile }
    val out = layout.buildDirectory.dir("generated/thai-font")
    inputs.file(zip)
    outputs.dir(out)
    doLast {
        val digest = MessageDigest.getInstance("SHA-1").digest(zip.get().asFile.readBytes())
        val dir = out.get().asFile
        dir.mkdirs()
        dir.resolve("thai-font.sha1").writeText(digest.joinToString("") { "%02x".format(it) })
    }
}

sourceSets.main {
    resources.srcDir(thaiFontHash)
}
