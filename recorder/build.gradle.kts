plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKmpLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.kotlinCompose)
}

kotlin {
    jvmToolchain(providers.gradleProperty("clipit.jdk").get().toInt())

    android {
        namespace = "com.dgmltn.clipit.recorder"
        compileSdk = providers.gradleProperty("clipit.compileSdk").get().toInt()
        minSdk = providers.gradleProperty("clipit.minSdk").get().toInt()
        androidResources { enable = true }
    }
    jvm()

    sourceSets {
        all {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
            languageSettings.optIn("androidx.compose.ui.ExperimentalComposeUiApi")
        }
        commonMain.dependencies {
            implementation(projects.domain)
            // The Compose compiler plugin runs on every target, and needs the runtime there.
            implementation(libs.compose.runtime)
            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.kermit)
        }
        // The screens live with the service: asking for capture consent is Android's own flow.
        androidMain.dependencies {
            implementation(projects.design)
            implementation(libs.koin.android)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.lifecycle.viewmodel)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.androidx.activity.compose)
            implementation(libs.compose.ui.tooling)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
