plugins {
    id("com.anatero.compose")
    id("com.anatero.library-publish")
}

kotlin {
    wasmJs { binaries.executable() }

    sourceSets {
        commonMain.dependencies {
            api(project(":nav3-navigator"))
        }
    }
}
