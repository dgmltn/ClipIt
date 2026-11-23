plugins {
    alias(libs.plugins.androidApplication)
    // AGP 9 provides built-in Kotlin support; the Compose compiler plugin is still needed for
    // setContent { }.
    alias(libs.plugins.kotlinCompose)
}

android {
    namespace = "com.dgmltn.clipit.android"
    compileSdk = providers.gradleProperty("clipit.compileSdk").get().toInt()

    defaultConfig {
        applicationId = "com.dgmltn.clipit"
        minSdk = providers.gradleProperty("clipit.minSdk").get().toInt()
        targetSdk = providers.gradleProperty("clipit.targetSdk").get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { jvmToolchain(providers.gradleProperty("clipit.jdk").get().toInt()) }

dependencies {
    implementation(projects.app)
    implementation(libs.compose.runtime)
    implementation(libs.compose.ui)
    implementation(libs.androidx.activity.compose)
    implementation(libs.kotlinx.coroutines.core)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
}
