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
        versionCode = providers.gradleProperty("clipit.versionCode").get().toInt()
        versionName = providers.gradleProperty("clipit.versionName").get()
    }

    // Release signing comes from the environment, which only the release workflow sets. Without
    // it, release builds come out unsigned.
    val keystore = providers.environmentVariable("ANDROID_KEYSTORE_FILE").orNull
    if (keystore != null) {
        signingConfigs {
            create("release") {
                storeFile = file(keystore)
                storePassword = providers.environmentVariable("ANDROID_KEYSTORE_PASSWORD").get()
                keyAlias = providers.environmentVariable("ANDROID_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("ANDROID_KEY_PASSWORD").get()
            }
        }
        buildTypes { getByName("release") { signingConfig = signingConfigs.getByName("release") } }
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
