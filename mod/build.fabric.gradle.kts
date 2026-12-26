plugins {
    id("dev.kikugie.loom-back-compat")
    java
}

group = sc.properties["mod.group"]
version = sc.properties["mod.version"]
base.archivesName = "${sc.properties["mod.id"]}-fabric-${sc.current.version}"

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    sc.current.parsed >= "1.20.5" -> JavaVersion.VERSION_21
    else -> JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/") { name = "FabricMC" }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

val isUnobf = sc.current.parsed >= "26.1"
val awFile = if (isUnobf) {
    val out = layout.buildDirectory.file("generated/accesswidener/stagecraft.accesswidener").get().asFile
    out.parentFile.mkdirs()
    out.writeText(
        rootProject.file("src/main/resources/stagecraft.accesswidener").readText()
            .replace("accessWidener\tv2\tnamed", "accessWidener\tv2\tofficial")
    )
    out
} else {
    rootProject.file("src/main/resources/stagecraft.accesswidener")
}

loom {
    splitEnvironmentSourceSets()
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")
    accessWidenerPath = awFile

    mods {
        create("stagecraft") {
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets.getByName("client"))
        }
    }
}

java {
    withSourcesJar()
    sourceCompatibility = requiredJava
    targetCompatibility = requiredJava
    toolchain {
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = requiredJava.majorVersion.toInt()
}

tasks.test {
    useJUnitPlatform()
}

tasks.processResources {
    inputs.property("version", project.version)
    inputs.property("mc_compat", sc.properties["mod.mc_compat"])
    inputs.property("java_ver", requiredJava.majorVersion)
    filesMatching("fabric.mod.json") {
        expand(
            "version" to project.version,
            "mc_compat" to sc.properties["mod.mc_compat"],
            "java_ver" to requiredJava.majorVersion,
        )
    }
    if (isUnobf) {
        filesMatching("stagecraft.accesswidener") {
            filter { line -> line.replace("accessWidener\tv2\tnamed", "accessWidener\tv2\tofficial") }
        }
    }
}
