plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKmpLibrary)
}

kotlin {
    jvmToolchain(providers.gradleProperty("clipit.jdk").get().toInt())

    android {
        namespace = "com.dgmltn.clipit.domain"
        compileSdk = providers.gradleProperty("clipit.compileSdk").get().toInt()
        minSdk = providers.gradleProperty("clipit.minSdk").get().toInt()
    }
    jvm()

    sourceSets {
        all { languageSettings.optIn("kotlin.time.ExperimentalTime") }
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.collections.immutable)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
