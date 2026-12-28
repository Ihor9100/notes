import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    // Turns flows, sealed types and enums into normal Swift. Kotlin's own Swift export cannot build Firebase yet (KT-91226).
    alias(libs.plugins.skie)
}

kotlin {
    android {
        namespace = "io.github.ihor9100.notes.shared"
        compileSdk {
            version = release(37) {
                minorApiLevel = 1
            }
        }
        minSdk = 26
        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }
        // Runs the common tests on this computer.
        withHostTest {}
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            // Firebase's Apple libraries are static, so a dynamic framework would crash at launch.
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.coroutines.core)
            api(libs.lifecycle.viewmodel)
            implementation(libs.firebase.auth)
            implementation(libs.firebase.firestore)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.coroutines.test)
        }
    }
}

skie {
    analytics {
        disableUpload = true
    }
    features {
        enableSwiftUIObservingPreview = true
    }
}
