plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKmpLibrary)
    alias(libs.plugins.ksp)
}

kotlin {
    jvmToolchain(providers.gradleProperty("clipit.jdk").get().toInt())

    android {
        namespace = "com.dgmltn.clipit.data"
        compileSdk = providers.gradleProperty("clipit.compileSdk").get().toInt()
        minSdk = providers.gradleProperty("clipit.minSdk").get().toInt()
    }
    jvm()

    sourceSets {
        all {
            languageSettings.optIn("kotlin.time.ExperimentalTime")
            languageSettings.optIn("kotlin.uuid.ExperimentalUuidApi")
        }
        commonMain.dependencies {
            api(projects.domain)
            api(libs.room3.runtime)
            implementation(libs.sqlite.bundled)
            api(libs.okio)
            implementation(libs.datastore.preferences.core)
            api(project.dependencies.platform(libs.koin.bom))
            api(libs.koin.core)
            implementation(libs.kermit)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.okio.fakefilesystem)
        }
    }
}

dependencies {
    add("kspAndroid", libs.room3.compiler)
    add("kspJvm", libs.room3.compiler)
}

ksp { arg("room.schemaLocation", "$projectDir/schemas") }
