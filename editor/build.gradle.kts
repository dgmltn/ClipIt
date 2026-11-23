plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKmpLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.kotlinCompose)
}

kotlin {
    jvmToolchain(providers.gradleProperty("clipit.jdk").get().toInt())

    android {
        namespace = "com.dgmltn.clipit.editor"
        compileSdk = providers.gradleProperty("clipit.compileSdk").get().toInt()
        minSdk = providers.gradleProperty("clipit.minSdk").get().toInt()
        withHostTest {}
    }

    sourceSets {
        all {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
            languageSettings.optIn("androidx.compose.ui.ExperimentalComposeUiApi")
        }
        androidMain.dependencies { implementation(libs.compose.ui.tooling) }
        commonMain.dependencies {
            implementation(projects.domain)
            implementation(projects.design)
            implementation(libs.lifecycle.viewmodel)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
