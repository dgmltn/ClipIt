plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKmpLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.kotlinCompose)
}

kotlin {
    jvmToolchain(providers.gradleProperty("clipit.jdk").get().toInt())

    android {
        namespace = "com.dgmltn.clipit.design"
        compileSdk = providers.gradleProperty("clipit.compileSdk").get().toInt()
        minSdk = providers.gradleProperty("clipit.minSdk").get().toInt()
        // Packs composeResources (the fonts) into the AAR, so the app's APK carries them.
        androidResources { enable = true }
    }

    sourceSets {
        all { languageSettings.optIn("kotlin.time.ExperimentalTime") }
        androidMain.dependencies {
            // Android Studio's preview renderer (ComposeViewAdapter); Android-only.
            implementation(libs.compose.ui.tooling)
        }
        commonMain.dependencies {
            api(projects.domain)
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.ui)
            api(libs.compose.material3)
            api(libs.compose.ui.tooling.preview)
            api(libs.compose.ui.backhandler)
            implementation(libs.compose.components.resources)
        }
    }
}

compose.resources { packageOfResClass = "com.dgmltn.clipit.design.resources" }
