plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    fabricApi = false
    oneconfig()
    modJson {
        onlyOn("ornithe") { accessWidener() }
    }
}
