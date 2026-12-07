plugins {
	id("net.fabricmc.fabric-loom") version "1.19.7"
	kotlin("jvm") version "2.5.0"
}

group = property("maven_group") as String
version = property("mod_version") as String
val modArchiveVersion = "${property("mod_version")}+mc${property("minecraft_version")}"

val loader = providers.gradleProperty("loom.platform").orElse("fabric").get()
require(loader == "fabric") { "The supported loader is fabric" }

base {
	archivesName.set("${property("archives_base_name")}-$loader")
}

repositories {
	maven("https://maven.fabricmc.net/")
	maven("https://maven.terraformersmc.com/releases/")
	maven("https://maven.quiltmc.org/repository/release/")
	maven("https://api.modrinth.com/maven")
	mavenCentral()
}

sourceSets {
	main {
		kotlin.setSrcDirs(
			listOf(
				"common/src/main/kotlin",
				"$loader/src/main/kotlin"
			)
		)
		resources.setSrcDirs(listOf("common/src/main/resources", "$loader/src/main/resources"))
		java.setSrcDirs(emptyList<String>())
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${property("minecraft_version")}")
	implementation("maven.modrinth:1eAoo2KR:${property("yacl_version")}")
	implementation("org.quiltmc.parsers:gson:0.2.1")
	implementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
	implementation("net.fabricmc:fabric-loader:${property("loader_version")}")
	implementation("net.fabricmc:fabric-language-kotlin:${property("fabric_kotlin_version")}")
	implementation("com.terraformersmc:modmenu:${property("modmenu_version")}")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
	compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_25)
}

tasks.withType<JavaCompile>().configureEach {
	options.release.set(25)
	options.encoding = "UTF-8"
}

java {
	withSourcesJar()
	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
}

tasks.named<org.gradle.api.tasks.bundling.AbstractArchiveTask>("jar") {
	archiveVersion.set(modArchiveVersion)
}

tasks.named<org.gradle.api.tasks.bundling.AbstractArchiveTask>("sourcesJar") {
	archiveVersion.set(modArchiveVersion)
}

tasks.processResources {
	inputs.property("version", project.version)
	inputs.property("minecraft_version", project.property("minecraft_version"))
	inputs.property("java_version", project.property("java_version"))
	inputs.property("loader_version", project.property("loader_version"))
	inputs.property("fabric_api_version", project.property("fabric_api_version"))
	filesMatching("fabric.mod.json") {
		expand(mapOf(
			"version" to project.version,
			"minecraft_version" to project.property("minecraft_version"),
			"java_version" to project.property("java_version"),
			"loader_version" to project.property("loader_version"),
			"fabric_api_version" to project.property("fabric_api_version")
		))
	}
}
