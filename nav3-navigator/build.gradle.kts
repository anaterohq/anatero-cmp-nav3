plugins {
    id("com.anatero.compose")
    id("com.anatero.library-publish")
}

kotlin {
    applyDefaultHierarchyTemplate()

    wasmJs { binaries.executable() }

    sourceSets {
        val nonAndroidMain by creating { dependsOn(commonMain.get()) }
        iosMain.get().dependsOn(nonAndroidMain)
        jvmMain.get().dependsOn(nonAndroidMain)
        wasmJsMain.get().dependsOn(nonAndroidMain)

        commonMain.dependencies {
            api(anatero.androidx.navigation3.ui)
        }
    }
}
