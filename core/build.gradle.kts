import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
  alias(libs.plugins.kotlin.multiplatform)
  alias(libs.plugins.android.library)
  alias(libs.plugins.android.lint)
  alias(libs.plugins.dokka)
  alias(libs.plugins.mavenPublish)
}

mavenPublishing {
  pom {
    name = "Regional Preferences Core"
    description = "Kotlin Multiplatform readers for OS-level regional preferences."
  }
}

kotlin {
  explicitApi()
  jvmToolchain(libs.versions.java.toolchain.get().toInt())

  @OptIn(ExperimentalAbiValidation::class)
  abiValidation {
    keepLocallyUnsupportedTargets.set(true)
  }

  @Suppress("UnstableApiUsage")
  android {
    namespace = "dev.sargunv.regionalpreferences"
    minSdk = libs.versions.android.minSdk.get().toInt()
    compileSdk {
      version =
        release(libs.versions.android.compileSdk.get().toInt()) {
          minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    withHostTestBuilder {}.configure {}

    compilations.configureEach {
      compileTaskProvider.configure {
        compilerOptions {
          jvmTarget = JvmTarget.valueOf("JVM_${libs.versions.java.androidTarget.get()}")
        }
      }
    }
  }

  jvm {
    compilerOptions {
      jvmTarget = JvmTarget.valueOf("JVM_${libs.versions.java.desktopTarget.get()}")
    }
  }

  iosArm64()
  iosSimulatorArm64()
  macosArm64()

  linuxX64()
  linuxArm64()
  mingwX64()

  js {
    useEsModules()
    browser()
    nodejs()
  }

  @OptIn(ExperimentalWasmDsl::class)
  wasmJs {
    browser()
    nodejs()
  }

  applyDefaultHierarchyTemplate()

  sourceSets {
    listOf(webMain, jsMain, wasmJsMain, jsTest, wasmJsTest).forEach {
      it { languageSettings { optIn("kotlin.js.ExperimentalWasmJsInterop") } }
    }

    listOf(
        appleMain,
        iosMain,
        iosArm64Main,
        iosSimulatorArm64Main,
        macosMain,
        macosArm64Main,
        linuxMain,
        linuxX64Main,
        linuxArm64Main,
        mingwMain,
        mingwX64Main,
      )
      .forEach { it { languageSettings { optIn("kotlinx.cinterop.ExperimentalForeignApi") } } }

    androidMain.dependencies { implementation(libs.androidx.core) }

    commonTest.dependencies { implementation(kotlin("test")) }

    getByName("androidHostTest").dependencies { implementation(libs.robolectric) }
  }
}
