import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.neoforged.moddevgradle.dsl.NeoForgeExtension

plugins {
    id("dev.prism")
}

group = "website.eccentric"
version = "2.0.0"

prism {
    metadata {
        modId = "eccentrictome"
        name = "Eccentric Tome"
        description = "Combine all of your guide books into a single tome."
        license = "LGPL-3.0"
        author("EccentricVamp")
        author("Thepigcat76")
        author("Leclowndu93150")
    }
    publishing {
        changelogFile = "CHANGELOG.md"
        type = STABLE
        curseforge {
            accessToken = providers.environmentVariable("CURSEFORGE_TOKEN")
            projectId = "597522"
        }
        modrinth {
            accessToken = providers.environmentVariable("MODRINTH_TOKEN")
            projectId = "ZtdULK5c"
        }
    }

    version("1.21.1") {
        parchmentMinecraftVersion = "1.21.1"
        parchmentMappingsVersion = "2024.11.17"
        fabric {
            loaderVersion = "0.19.5"
            rawProject { gameTests() }
            fabricApi("0.116.17+1.21.1")
            publishingDependencies { requires("fabric-api") }
        }
        neoforge {
            loaderVersion = "21.1.252"
            rawProject { gameTests() }
        }
    }
    version("26.1.2") {
        fabric {
            loaderVersion = "0.19.5"
            rawProject { gameTests() }
            fabricApi("0.155.3+26.1.2")
            publishingDependencies { requires("fabric-api") }
        }
        neoforge {
            loaderVersion = "26.1.2.124"
            rawProject { gameTests() }
        }
    }
}

fun Project.gameTests() {
    val sourceSets = the<SourceSetContainer>()
    val main = sourceSets.getByName("main")
    val gametest = sourceSets.create("gametest") {
        java.srcDir("../common/src/gametest/java")
        resources.srcDir("../common/src/gametest/resources")
        compileClasspath += main.compileClasspath + main.output
        runtimeClasspath += main.runtimeClasspath + main.output
    }
    val runDirectory = file("runs/${parent!!.name}/$name/gametest")

    extensions.findByType<LoomGradleExtensionAPI>()?.apply {
        mods.maybeCreate("eccentrictome").sourceSet(main)
        mods.maybeCreate("eccentrictome_gametest").sourceSet(gametest)
        runs.create("gameTestServer") {
            server()
            source(gametest)
            runDir(relativePath(runDirectory))
            vmArg("-Dfabric-api.gametest")
            vmArg("-Dfabric-api.gametest.report-file=${layout.buildDirectory.file("gametest/report.xml").get().asFile}")
        }
    }
    extensions.findByType<NeoForgeExtension>()?.apply {
        mods.getByName("eccentrictome").sourceSet(gametest)
        runs.create("gameTestServer") {
            type.set("gameTestServer")
            sourceSet.set(gametest)
            gameDirectory.set(runDirectory)
        }
    }
}
