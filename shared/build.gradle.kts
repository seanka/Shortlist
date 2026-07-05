import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.sqldelight)
    alias(libs.plugins.kmpNativeCoroutines)
    kotlin("native.cocoapods")
}

kotlin {
    compilerOptions {
        // expect/actual classes are still flagged Beta; the project relies on
        // the pattern intentionally (Platform, secure storage, schedulers).
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    // Android target (new AGP 9 Kotlin Multiplatform library plugin DSL).
    android {
        namespace = "coffee.fore.shortlist"
        compileSdk = libs.versions.compileSdk.get().toInt()
        minSdk = libs.versions.minSdk.get().toInt()

        withHostTestBuilder {}

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    // iOS targets.
    iosX64()
    iosArm64()
    iosSimulatorArm64()

    // CocoaPods integration: produces the `Shared` framework consumed by iosApp.
    // Publish for Xcode with `./gradlew :shared:podPublishDebugXCFramework`.
    cocoapods {
        name = "Shared"
        version = "1.0.0"
        summary = "Shortlist shared business logic (KMP)"
        homepage = "https://github.com/seananderson/Shortlist"
        ios.deploymentTarget = "15.0"
        podfile = project.file("../iosApp/Podfile")
        framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kmp.nativecoroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.sqldelight.runtime)
            implementation(libs.sqldelight.coroutines.extensions)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.sqldelight.android.driver)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
            implementation(libs.sqldelight.native.driver)
        }
        // Host (JVM) unit tests use the in-memory JDBC SQLite driver.
        getByName("androidHostTest").dependencies {
            implementation(libs.sqldelight.sqlite.driver)
        }
    }
}

sqldelight {
    databases {
        create("ShortlistDatabase") {
            packageName.set("coffee.fore.shortlist.db")
        }
    }
}
