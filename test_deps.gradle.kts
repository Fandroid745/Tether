repositories { mavenCentral() }
configurations { create("testConfig") }
dependencies { "testConfig"("net.dankito.readability4j:readability4j:1.0.8") }
task("resolveDeps") {
    doLast {
        configurations.getByName("testConfig").files.forEach { println(it) }
    }
}
