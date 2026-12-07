plugins {
	id("dev.architectury.loom") version "1.17.493"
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

loom {
	mixin {
		useLegacyMixinAp = false
	}
}

repositories {
	maven("https://maven.fabricmc.net/")
	maven("https://maven.terraformersmc.com/releases/")
	maven("https://maven.isxander.dev/releases")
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
	mappings(loom.officialMojangMappings())
	modImplementation("maven.modrinth:1eAoo2KR:${property("yacl_version")}")
	modImplementation("org.quiltmc.parsers:gson:0.2.1")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
	modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
	modImplementation("net.fabricmc:fabric-language-kotlin:${property("fabric_kotlin_version")}")
	modImplementation("com.terraformersmc:modmenu:${property("modmenu_version")}")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
	compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
}

tasks.withType<JavaCompile>().configureEach {
	options.release.set(21)
	options.encoding = "UTF-8"
}

tasks.named<org.gradle.api.tasks.bundling.AbstractArchiveTask>("remapJar") {
	archiveVersion.set(modArchiveVersion)
}

tasks.named<org.gradle.api.tasks.bundling.AbstractArchiveTask>("remapSourcesJar") {
	archiveVersion.set(modArchiveVersion)
}

tasks.processResources {
	inputs.property("version", project.version)
	inputs.property("minecraft_version", project.property("minecraft_version"))
	filesMatching("fabric.mod.json") {
		expand(mapOf(
			"version" to project.version,
			"minecraft_version" to project.property("minecraft_version")
		))
	}
}

java {
	withSourcesJar()
	sourceCompatibility = JavaVersion.VERSION_21
	targetCompatibility = JavaVersion.VERSION_21
}
